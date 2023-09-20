package com.vanvov.modules.common.service;

import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ModuleServiceImpl implements IModuleService {
    private final EptTemplateMapper templateMapper;

    private final EptPriceTagMapper priceTagMapper;

    private final EptGoodsMapper goodsMapper;

    private final IEptGoodsExpandService goodsExpandService;

    private final IEptStationService stationService;

    private final IEptResolutionService resolutionService;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    private final GoodsUtils goodsUtils;

    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    /**
     * @param resolutionId 尺寸ID
     * @return 价签下发旋转的角度
     */
    private int degree(Serializable resolutionId) {
        if (resolutionId != null) {
            EptResolution resolution = resolutionService.getById(resolutionId);
            return (resolution == null || resolution.getToRotate() == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;
        }
        return 0;
    }

    /**
     * @param id 模板ID
     */
    @Override
    public EptTemplateJson readCacheTemplate(Long id) {
        String str = redisCacheService.getHashMap(RedisKey.TEMPLATE_CACHE, String.valueOf(id));
        if (str == null || str.length() == 0) {
            EptTemplate value = templateMapper.selectById(id);
            str = Optional.ofNullable(value).map(EptTemplate::getTemplateData).filter(JSON::isValidObject).orElse(null);
            if (str == null) throw new CustomI18nException("template.data.not.found", id);
            writeCacheTemplate(id, str);
        }
        // TODO
        str = str.replace("templateResolution", "resolutionId");
        return JSON.parseObject(str, EptTemplateJson.class);
    }

    @Override
    public void writeCacheTemplate(Long id, String data) {
        redisCacheService.setHashMap(RedisKey.TEMPLATE_CACHE, String.valueOf(id), data);
    }

    @Override
    public int deleteCacheTemplate(Long[] serializables) {
        return redisCacheService.removeHashMap(RedisKey.TEMPLATE_CACHE, Arrays.stream(serializables).map(String::valueOf).toArray(Object[]::new));
    }

    /**
     * @param t     价签信息
     * @param goods 绑定的商品
     * @param photo 下发图片
     */
    @Override
    public void rQueue(EptPriceTag t, Map<String, Object> goods, TriggerType triggerType, String photo) {
        // 更新价签
        if (/*true || */priceTagMapper.updateById(t) == 0) {
            log.error("TEMPLATE RENDER: [{}] 更新失败", t.getTagCode());
            return;
        }
        if (photo == null) return;
        // 查询绑定的基站
        String num = stationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, t.getStationId()).oneOpt().map(EptStation::getStationNum).orElse("");
        EptSendQueue queue = new EptSendQueue();
        // 队列ID
        long queueId = StrUtils.snowId();
        queue.setQueueId(queueId);
        // 任务ID
        queue.setPacketSn(StrUtils.shortId());
        // 签编码
        queue.setTagCode(t.getTagCode());
        // 设置待更新
        queue.setStatus(QueueStatus.READY);
        // 下发商品ID
        queue.setGoodsId((Long) goods.get("goodsId"));
        // 下发条码
        queue.setBarCode((String) goods.get("barCode"));
        // 下发商品名称
        queue.setGoodsName((String) goods.get("goodsName"));
        // 商品零售价
        queue.setRetailPrice((BigDecimal) goods.get("retailPrice"));
        // 下发的门店
        queue.setDeptId(t.getDeptId());
        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setResolutionId(t.getResolutionId());
        // 下发时间
        queue.setSendTime(new Date());
        // 下发类型
        queue.setTriggerType(triggerType);

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", t.getTagCode(), goods.get("goodsName"));
            return;
        }
        // 未绑定基站
        if ("".equals(num)) {
            queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED).set(EptSendQueue::getErr, QueueError.NOT_BIND_STATION).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
            return;
        }
        // 构建下发数据
        TagQueue topic = new TagQueue(t.getTagCode());
        // 任务ID
        topic.setQueueId(String.valueOf(queueId));
        // 标识
        topic.setPacketSn(queue.getPacketSn());
        // 基站编号
        topic.setStationNum(num);
        // 下发图片
        topic.setImageStr(photo);
        // 发送标识
        topic.setStatus((byte) 0);

        redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + queueId, topic, 30, TimeUnit.MINUTES);

        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptPriceTag::getTagId).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).eq(EptPriceTag::getTagId, t.getTagId());
        // 判断价签是否在线
        if (priceTagMapper.selectCount(wrapper) > 0) {
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue))) {
                // 设置状态为更新中
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).eq(EptSendQueue::getQueueId, queueId).update();
                logger.info("[TASK] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));

                String sn = topic.getTagCode() + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), queue.getTagCode(), 30, TimeUnit.MINUTES);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            } else {
                // 消息发送失败
                queueService.lambdaUpdate().set(EptSendQueue::getErr, QueueError.NOT_SEND).eq(EptSendQueue::getQueueId, queueId).update();
                logger.error("[TASK] 价签刷新下发失败: {}", topic);
            }
        } else {
            // 价签不在线
            queueService.lambdaUpdate().set(EptSendQueue::getErr, QueueError.OFFLINE).eq(EptSendQueue::getQueueId, queueId).update();
            logger.error("[TASK] 价签不在线: {}", t.getTagCode());
        }
    }

    /**
     * @param attributes 组件
     */
    @Override
    public void rAttr(List<EptAttribute> attributes, Map<String, Object> obj, boolean skip) {
        if (skip && obj.size() == 0) return;
        for (EptAttribute attribute : attributes) {
            String value = " ";
            String name = attribute.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            switch (attribute.getType()) {
                case "d-barcode":
                    Object barCode = obj.get("barCode");
                    if (barCode == null || "".equals(barCode)) {
                        attribute.setText(null);
                        continue;
                    }
                    attribute.setText((String) barCode);
                    break;
                case "d-qrcode":
                    Object qrcodeUrl = obj.get("qrcodeUrl");
                    if (qrcodeUrl == null || "".equals(qrcodeUrl)) {
                        attribute.setText(null);
                        continue;
                    }
                    attribute.setText((String) qrcodeUrl);
                    break;
                case "d-image":
                    // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                    Object photo = obj.get("goodsPhoto");
                    if (photo == null) {
                        continue;
                    }
                    attribute.setImg((String) photo);
                    break;
                default:
                    String text = attribute.getText();
                    if (StrUtils.isFloat(value)) {
                        if ("true".equals(attribute.getArabic())) {
                            String[] arabic = {"٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"};
                            StringBuilder builder = new StringBuilder();
                            for (int i = 0; i < value.length(); i++) {
                                if (value.charAt(i) == 0x2e) {
                                    builder.append(".");
                                    continue;
                                }
                                builder.append(arabic[(value.charAt(i) - 0x30)]);
                            }
                            value = builder.toString();
                        } else if ("true".equals(attribute.getFormat())) {
                            StringBuilder builder = new StringBuilder(value);
                            int index = builder.indexOf(".") - 3;
                            for (int i = index; i > 0; i -= 3) {
                                builder.insert(i, ",");
                            }
                            value = builder.toString();
                        }
                    }
                    // 替换商品内容
                    attribute.setText(text.replaceAll("\\{\\{.+}}", value));
            }
        }
    }

    /**
     * @param bgColor 画布背景色
     * @param bytes   模版数据
     * @param color   颜色
     * @param func    消费端
     */
    @Override
    public void mixRGBPixels(String bgColor, List<EptTemplateBytes> bytes, String color, int degree, int width, int height, Consumer<BufferedImage[]> func) {
        if (bytes == null || bytes.size() == 0) {
            return;
        }
        // 翻转
        final boolean rotate = degree != 0;
        // 颜色
        final ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(color);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;

        // 效果图
        BufferedImage[] cache = new BufferedImage[3];
        cache[0] = ImageUtils.defaultBufferImage(width, height, ImageUtils.str2color(bgColor));
        // 画布
        for (int i = 1; i < cache.length; i++) {
            Color bgColour = null;
            if (i == 1 && "black".equalsIgnoreCase(bgColor)) {
                bgColour = Color.BLACK;
            } else if (i == 2 && "red".equalsIgnoreCase(bgColor)) {
                bgColour = Color.RED;
            }
            cache[i] = ImageUtils.createBufferImage(rotate ? height : width, rotate ? width : height, BufferedImage.TYPE_BYTE_BINARY, bgColour == null ? Color.WHITE : bgColour);
        }
        bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();

            for (int i = 0; i < tWidth; i++) {
                for (int j = 0; j < tHeight; j++) {
                    int rgb = buffer.getRGB(i, j);
                    // 透明
                    if (((rgb >> 24) & 0xff) == 0) continue;
                    // 红色
                    int rx = (rgb >> 16) & 0xff;
                    // 绿色
                    int gx = (rgb >> 8) & 0xff;
                    // 蓝色
                    int bx = rgb & 0xff;
                    // 颜色近似值
                    byte near = ShakeRGB.findNearestColor(new ShakeRGB.RGBTriple(rx, gx, bx), triples);

                    // 坐标偏移量
                    int offsetX_0 = (x + i);
                    int offsetY_0 = (y + j);
                    // 预览效果
                    if (offsetX_0 < width && offsetY_0 < height && offsetX_0 > 0 && offsetY_0 > 0) {
                        if (near == 0) {
                            cache[0].setRGB(offsetX_0, offsetY_0, black);// 提取黑色
                        } else if (near == 1) {
                            cache[0].setRGB(offsetX_0, offsetY_0, rgb);// 保持颜色
                        } else {
                            cache[0].setRGB(offsetX_0, offsetY_0, white);
                        }
                    }
                    int offsetX = rotate ? (y + j) : (x + i);
                    int offsetY = rotate ? (width - x - i) : (y + j);
                    // 二值化效果
                    for (int index = 1; index < cache.length; index++) {
                        if (offsetX >= cache[index].getWidth() || offsetY >= cache[index].getHeight() || offsetX < 0 || offsetY < 0) {
                            continue;
                        }
                        if (index == 1 && near == 0) {
                            cache[index].setRGB(offsetX, offsetY, black);// 黑色
                        } else if (index == 1) {
                            cache[index].setRGB(offsetX, offsetY, white);// 白色
                        } else {
                            cache[index].setRGB(offsetX, offsetY, near == 0 ? white : rgb);// 提取红色/黄色
                        }
                    }
                }
            }
        });
        func.accept(cache);
    }

    /**
     * @param bytes 数据源
     * @param cache 图像
     * @param color 颜色混合模式
     */
    @Override
    public void mixRGB(List<EptTemplateBytes> bytes, BufferedImage cache, String color) {
        int width = cache.getWidth();
        int height = cache.getHeight();
        // 颜色
        final ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(color);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;

        for (EptTemplateBytes t : bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).toArray(EptTemplateBytes[]::new)) {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();

            for (int i = 0; i < tWidth; i++) {
                for (int j = 0; j < tHeight; j++) {
                    int rgb = buffer.getRGB(i, j);
                    // 透明
                    if (((rgb >> 24) & 0xff) == 0) continue;
                    // 红色
                    int rx = (rgb >> 16) & 0xff;
                    // 绿色
                    int gx = (rgb >> 8) & 0xff;
                    // 蓝色
                    int bx = rgb & 0xff;
                    // 坐标偏移量
                    int offsetX = x + i;
                    int offsetY = y + j;
                    if (offsetX >= width || offsetY >= height) continue;
                    // 颜色近似值
                    byte near = ShakeRGB.findNearestColor(new ShakeRGB.RGBTriple(rx, gx, bx), triples);
                    if (near == 0) {
                        cache.setRGB(offsetX, offsetY, black);// 提取黑色
                    } else if (near == 1) {
                        cache.setRGB(offsetX, offsetY, rgb);// 提取红色/黄色
                    } else {
                        cache.setRGB(offsetX, offsetY, white);
                    }
                }
            }
        }
    }

    /**
     * @param bytes 数据源
     * @param cache 图像
     */
    @Override
    public void RGB(List<EptTemplateBytes> bytes, BufferedImage cache) {
        Graphics2D g2d = cache.createGraphics();
        for (EptTemplateBytes t : bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).toArray(EptTemplateBytes[]::new)) {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();
            g2d.drawImage(buffer, x, y, tWidth, tHeight, null);
        }
        g2d.dispose();
    }

    /**
     * 根据价签查询商品
     *
     * @param tags   价签列表
     * @param type   0原价 1百分比 2数值
     * @param fields 变价属性
     */
    private Map<Long, Map<String, Object>> relationGoodsList(List<EptPriceTag> tags, String type, Map<String, Map<String, String>> fields) {
        if (tags == null || tags.size() == 0) return new HashMap<>();
        // 查询商品
        Long[] gList = tags.stream().map(EptPriceTag::getGoodsId).filter(Objects::nonNull).toArray(Long[]::new);
        if (gList.length == 0) return new HashMap<>();

        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(gList.length == 1, EptGoods::getGoodsId, gList[0]).in(gList.length > 1, EptGoods::getGoodsId, Arrays.asList(gList));
        List<EptGoods> goods = goodsMapper.selectList(wrapper);
        if (goods == null || goods.size() == 0) {
            log.info("[QUEUE] 没有相关的商品 {}", tags);
            return new HashMap<>();
        }
        // 查询商品扩展属性
        List<EptGoodsExpand> expands = goodsExpandService.lambdaQuery().eq(gList.length == 1, EptGoodsExpand::getGoodsId, gList[0]).in(gList.length > 1, EptGoodsExpand::getGoodsId, Arrays.asList(gList)).list();
        Map<Long, Map<Long, String>> mExpands;
        if (expands == null || expands.size() == 0) {
            mExpands = new HashMap<>();
        } else {
            mExpands = expands.stream().collect(Collectors.groupingBy(EptGoodsExpand::getGoodsId)).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, t -> t.getValue().stream().filter(t1 -> t1.getFieldId() != null).collect(Collectors.toMap(EptGoodsExpand::getFieldId, t1 -> StringUtils.isBlank(t1.getValue()) ? " " : t1.getValue(), (v1, v2) -> v1))));
        }
        // 商品属性
        final List<String> strings = goodsUtils.goodsFields();
        // 商品扩展属性
        final Map<String, Long> expandFields = goodsUtils.goodsExpandFields(goods.get(0).getDeptId());
        //TODO 并行计算
        return goods.parallelStream().collect(Collectors.toMap(EptGoods::getGoodsId, eptGoods -> {
            Map<String, Object> obj = new HashMap<>();
            obj.put("goodsId", eptGoods.getGoodsId());
            obj.put("deptId", eptGoods.getDeptId());
            BigDecimal zero = new BigDecimal(0).setScale(2, RoundingMode.UP);
            for (String t : strings) {
                // 方法名
                String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
                // 值
                Object value = ReflectUtil.invoke(eptGoods, method);
                // 赋值
                if (fields.containsKey(t) && StrUtils.isFloat(value)) {
                    if ("0".equals(type)) {
                        obj.put(t, value);
                    } else {
                        Map<String, String> tMap = fields.get(t);
                        BigDecimal mValue = new BigDecimal(value.toString());
                        BigDecimal tValue = ("0".equals(tMap.get("type")) ? mValue.multiply(new BigDecimal(tMap.get("value"))) : mValue.subtract(new BigDecimal(tMap.get("value")))).setScale(2, RoundingMode.UP);
                        obj.put(t, (tValue.compareTo(new BigDecimal(0)) > 0 ? tValue : zero));
                    }
                } else {
                    obj.put(t, value);
                }
            }
            Map<Long, String> eptGoodsExpands = mExpands.get(eptGoods.getGoodsId());
            // 此商品扩展属性有值
            if (eptGoodsExpands != null) {
                for (Map.Entry<String, Long> entry : expandFields.entrySet()) {
                    // 匹配字段ID
                    if (eptGoodsExpands.containsKey(entry.getValue())) {
                        String value = eptGoodsExpands.get(entry.getValue());
                        // 赋值
                        if (fields.containsKey(entry.getKey()) && StrUtils.isFloat(value)) {
                            if ("0".equals(type)) {
                                obj.put(entry.getKey(), value);
                            } else {
                                Map<String, String> tMap = fields.get(entry.getKey());
                                BigDecimal mValue = new BigDecimal(value);
                                BigDecimal tValue = ("0".equals(tMap.get("type")) ? mValue.multiply(new BigDecimal(tMap.get("value"))) : mValue.subtract(new BigDecimal(tMap.get("value")))).setScale(2, RoundingMode.UP);
                                obj.put(entry.getKey(), (tValue.compareTo(new BigDecimal(0)) > 0 ? tValue : zero));
                            }
                        } else {
                            obj.put(entry.getKey(), value);
                        }
                    }
                }
            }
            return obj;
        }, (v1, v2) -> v1));
    }

    /**
     * @param jo 模版
     */
    @Override
    public <T> T render(@NotNull(message = "template.data.empty") EptTemplateJson jo, Function<BufferedImage, T> func) {
        // 画板属性
        if (jo.getStage() == null) {
            throw new CustomI18nException("template.config.empty");
        }
        EptCanvas stage = jo.getStage();
        String bg = Optional.ofNullable(stage.getBackgroundColor()).filter(t -> !"transparent".equals(t)).orElse("white");
        BufferedImage cache = ImageUtils.defaultBufferImage(stage.getWidth(), stage.getHeight(), ImageUtils.str2color(bg));
        // 渲染颜色模式
        boolean mode = resolutionService.lambdaQuery().select(EptResolution::getMode).eq(EptResolution::getResolutionId, stage.getResolutionId()).oneOpt().map(t -> "0".equals(t.getMode())).orElse(false);
        // 有效组件
        Map<String, List<EptAttribute>> mAttr = jo.getAttributes().stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(EptAttribute::isShow).peek(t -> t.setKeep(t.isKeep() && mode)).collect(Collectors.groupingBy(t -> t.getType().contains("d-") ? "DYNAMIC" : "SHARE"));
        if (mAttr.size() == 0) return func.apply(cache);

        List<EptAttribute> attributes = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
        Map<String, Object> obj = Optional.ofNullable(stage.getGoodsId()).map(t -> goodsMapper.selectOne(new LambdaQueryWrapper<EptGoods>().eq(EptGoods::getGoodsId, stage.getGoodsId()))).map(goodsUtils::goodsExpands).orElse(new HashMap<>());

        List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
        rAttr(dynamic, obj, true);
        attributes.addAll(dynamic);
        try {
            List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributes, 1920, stage.getDeviceColor());
            if (mode) {
                mixRGB(templateBytes, cache, stage.getDeviceColor());
            } else {
                RGB(templateBytes, cache);
            }
        } catch (WriterException e) {
            log.error("RENDER", e);
            throw new CustomI18nException("template.render.error");
        }
        return func.apply(cache);
    }

    /**
     * @param id        模版ID
     * @param tags      价签
     * @param configure 渲染配置
     */
    @SneakyThrows
    private void renderTemplate(Long id, List<EptPriceTag> tags, ModuleConfigure configure) {
        if (tags == null || tags.size() == 0) {
            log.warn("No tag is bound. {}", id);
            return;
        }
        // 渲染开始
        long sec = System.currentTimeMillis();
        EptTemplateJson jo = readCacheTemplate(id);
        if (jo == null || jo.getStage() == null) {
            log.warn("No templates related to {} were found.", id);
            return;
        }
        EptCanvas stage = jo.getStage();
        String bg = Optional.ofNullable(stage.getBackgroundColor()).filter(t -> !"transparent".equals(t)).orElse("white");
        final Color bgColor = ImageUtils.str2color(bg);
        // 渲染颜色模式
        boolean mode = resolutionService.lambdaQuery().select(EptResolution::getMode).eq(EptResolution::getResolutionId, stage.getResolutionId()).oneOpt().map(t -> "0".equals(t.getMode())).orElse(false);
        // 有效组件
        Map<String, List<EptAttribute>> mAttr = jo.getAttributes().stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(EptAttribute::isShow).peek(t -> t.setKeep(t.isKeep() && mode)).collect(Collectors.groupingBy(t -> t.getType().contains("d-") ? "DYNAMIC" : "SHARE"));
        if (mAttr.size() == 0) {
            log.warn("模版中没有有效的组件: {}", jo);
            return;
        }
        Map<Long, Map<String, Object>> mGoods = relationGoodsList(tags, configure.getType(), configure.getFields());
        // 公共组件
        List<EptAttribute> attributes = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
        List<EptTemplateBytes> bytes = ImageDrawUtils.drawElements(attributes, 1920, stage.getDeviceColor());
        if (mode) {
            // 前置URL
            final String httpPre = VanvConfig.getHttpPre();
            // 缓存相同的渲染结果
            ConcurrentHashMap<Long, BufferedImage[]> buffer = new ConcurrentHashMap<>();
            // 旋转
            int degree = degree(stage.getResolutionId());
            tags.parallelStream().forEach(t -> {
                long sec1 = System.currentTimeMillis();
                Long key = t.getGoodsId() == null ? 0 : t.getGoodsId();
                Map<String, Object> obj = Optional.ofNullable(mGoods.get(key)).orElse(new HashMap<>());
                if (!buffer.containsKey(key)) {
                    // 拷贝替换
                    List<EptAttribute> attributeList = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>()).stream().map(t1 -> CglibBeanCopierUtils.copyProperties(t1, EptAttribute.class)).collect(Collectors.toList());
                    rAttr(attributeList, obj, false);
                    try {
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeList, 1920, stage.getDeviceColor());
                        templateBytes.addAll(bytes);

                        mixRGBPixels(bg, templateBytes, stage.getDeviceColor(), degree, stage.getWidth(), stage.getHeight(), t1 -> buffer.put(key, t1));
                    } catch (WriterException e) {
                        log.error("TEMPLATE RENDER MIX_RGB ERROR:", e);
                        return;
                    }
                }
                BufferedImage[] images = buffer.get(key);
                if (images == null) {
                    log.warn("TEMPLATE RENDER MIX_RGB EMPTY {}", stage.getName());
                    return;
                }
                // FIXME 移除价签图片前缀
                t.setImgSrc(FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), t.getTagId(), ImageDrawUtils.IMAGE_FORMAT, images[0], VanvConfig.getProfile()));
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i < images.length; i++) {
                    String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), String.format("%s_%d", t.getTagId(), i), ImageDrawUtils.IMAGE_FORMAT, images[i], VanvConfig.getProfile());
                    builder.append(httpPre).append(str);
                    if (i < images.length - 1) {
                        builder.append("#");
                    }
                }
                log.info("{} => {} MIX_渲染耗时:{}ms", jo.getStage().getName(), t.getTagCode(), (System.currentTimeMillis() - sec1));
                rQueue(t, obj, configure.getTrigger(), builder.toString());
            });
        } else {
            // 缓存相同的渲染结果
            ConcurrentHashMap<Long, BufferedImage> buffer = new ConcurrentHashMap<>();
            // 并行执行
            tags.parallelStream().forEach(t -> {
                long sec1 = System.currentTimeMillis();
                Long key = t.getGoodsId() == null ? 0 : t.getGoodsId();
                Map<String, Object> obj = Optional.ofNullable(mGoods.get(key)).orElse(new HashMap<>());
                if (!buffer.containsKey(key)) {
                    // 拷贝替换
                    List<EptAttribute> attributeList = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(Collections.emptyList()).stream().map(t1 -> CglibBeanCopierUtils.copyProperties(t1, EptAttribute.class)).collect(Collectors.toList());
                    rAttr(attributeList, obj, false);
                    try {
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeList, 1920, stage.getDeviceColor());
                        templateBytes.addAll(bytes);
                        BufferedImage cache = ImageUtils.defaultBufferImage(stage.getWidth(), stage.getHeight(), bgColor);
                        RGB(templateBytes, cache);
                        buffer.put(key, cache);
                    } catch (WriterException e) {
                        log.error("TEMPLATE RENDER RGB ERROR:", e);
                        return;
                    }
                }
                String imgSrc = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), t.getTagId(), ImageDrawUtils.IMAGE_JPEG_FORMAT, buffer.get(key), VanvConfig.getProfile());
                int nLast = t.getNLast() + 1;
                t.setNLast(nLast < 10 ? nLast : 1);
                t.setImgSrc(imgSrc);
                log.info("{} => {} RGB_渲染耗时:{}ms", jo.getStage().getName(), t.getTagCode(), (System.currentTimeMillis() - sec1));
                rQueue(t, obj, configure.getTrigger(), null);
            });
        }
        log.info("{} => {} T渲染耗时:{}ms", jo.getStage().getName(), tags.size(), (System.currentTimeMillis() - sec));
    }

    /**
     * @param configure 渲染配置
     * @param column    查询列
     * @param val       ID
     */
    @Override
    public void renderBachBySearch(ModuleConfigure configure, SFunction<EptPriceTag, ?> column, Object... val) {
        if (val == null || val.length == 0) {
            log.warn("Missing bound product ID or template ID.");
            return;
        }
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper = wrapper.select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTemplateId, EptPriceTag::getStationId, EptPriceTag::getGoodsId, EptPriceTag::getDeptId, EptPriceTag::getResolutionId, EptPriceTag::getNLast);
        wrapper.eq(val.length == 1, column, val[0]).in(val.length > 1, column, val).isNotNull(EptPriceTag::getTemplateId);
        // 所有相关的价签
        final List<EptPriceTag> tags = priceTagMapper.selectList(wrapper);
        if (tags == null || tags.size() == 0) {
            log.warn("No associated tags found.");
            return;
        }
        // 延迟500ms执行
        executorService.schedule(() -> {
            Map<Long, List<EptPriceTag>> map;
            if (configure.getTemplate() == null || configure.getTemplate().isEmpty()) {
                // 常规模版
                map = tags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
            } else {
                final Map<Long, Long> mTemplate = configure.getTemplate();
                // 更换模版
                map = tags.stream().collect(Collectors.groupingBy(t -> mTemplate.containsKey(t.getResolutionId()) ? mTemplate.get(t.getResolutionId()) : t.getTemplateId()));
            }
            // 并行渲染
            map.entrySet().parallelStream().forEach(t -> renderTemplate(t.getKey(), t.getValue(), configure));
        }, 500, TimeUnit.MILLISECONDS);
    }
}