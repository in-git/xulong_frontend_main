package com.vanvov.modules.common.service;

import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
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
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@AllArgsConstructor(onConstructor_ = @Autowired)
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
     * 根据价签查询基站
     *
     * @param tags 价签列表
     */
    private Map<Long, EptStation> relationStationList(List<EptPriceTag> tags) {
        if (tags == null || tags.size() == 0) return new HashMap<>();
        // 所有基站的ID
        List<Long> list = tags.stream().map(EptPriceTag::getStationId).distinct().collect(Collectors.toList());
        // 查询基站
        List<EptStation> stations = stationService.lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum, EptStation::getMac).eq(list.size() == 1, EptStation::getStationId, list.get(0)).in(list.size() > 1, EptStation::getStationId, list).list();

        return Optional.ofNullable(stations).map(t -> t.stream().collect(Collectors.toMap(EptStation::getStationId, t1 -> t1, (v1, v2) -> v1))).orElse(new HashMap<>());
    }

    /**
     * @param ids    价签ID
     * @param bytes  图源
     * @param width  宽度
     * @param height 高度
     * @param degree 翻转
     * @param color  颜色
     */
    @Override
    public Map<Long, EptRenderResult> extractPixels(List<EptTemplateBytes> bytes, int width, int height, int degree, String color, Long... ids) {
        if (bytes == null || bytes.size() == 0) return new HashMap<>();
        // 翻转
        final boolean rotate = degree != 0;
        // 颜色
        final ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(color);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (244 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;
        // 红色
        final int red = (255 << 24) + (255 << 16);
        // 效果图
        BufferedImage image = ImageUtils.createWhiteBufferImage(width, height);
        // 画布
        BufferedImage[] cache = new BufferedImage[2];
        for (int i = 0; i < cache.length; i++) {
            cache[i] = ImageUtils.createWhiteBufferImage(rotate ? height : width, rotate ? width : height, BufferedImage.TYPE_BYTE_BINARY);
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

                    int offsetX = rotate ? (y + j) : (x + i);
                    int offsetY = rotate ? (width - i - 1 - x) : (y + j);
                    // 效果图
                    if (offsetX_0 < width && offsetY_0 < height) {
                        if (near == 0) {
                            image.setRGB(offsetX_0, offsetY_0, black);// 提取黑色
                        } else if (near == 1) {
                            image.setRGB(offsetX_0, offsetY_0, red);// 提取红色/黄色
                        } else {
                            image.setRGB(offsetX_0, offsetY_0, white);
                        }
                    }
                    // 下发图
                    for (int index = 0; index < cache.length; index++) {
                        if (offsetX >= cache[index].getWidth() || offsetY >= cache[index].getHeight()) continue;
                        if (index == 0 && near == 0) {
                            cache[index].setRGB(offsetX, offsetY, rgb);// 黑色
                        } else if (index == 0) {
                            cache[index].setRGB(offsetX, offsetY, white);// 白色
                        } else {
                            cache[index].setRGB(offsetX, offsetY, near == 0 ? white : rgb);// 提取红色/黄色
                        }
                    }
                }
            }
        });

        String pre = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;
        Map<Long, EptRenderResult> r = new HashMap<>();
        for (Long id : ids) {
            EptRenderResult t = new EptRenderResult();
            t.setSrc(pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), id, ImageDrawUtils.IMAGE_FORMAT, image, VanvConfig.getProfile()));
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < cache.length; i++) {
                String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), String.format("%s_%d", id, i + 1), ImageDrawUtils.IMAGE_FORMAT, cache[i], VanvConfig.getProfile());
                builder.append(pre).append(str);
                if (i < cache.length - 1) {
                    builder.append("#");
                }
            }
            t.setPhoto(builder.toString());
            r.put(id, t);
        }
        return r;
    }

    /**
     * @param value 模板数据
     * @param func  回调
     */
    @SneakyThrows
    @Override
    public <T> T renderTemplate(@NotNull(message = "template not be null!") @Valid EptTemplateJson value, Function<List<EptTemplateBytes>, T> func) {
        // 画布属性
        EptCanvas canvas = value.getStage();
        if (canvas == null) throw new CustomException("template config not be null!");
        // 绘制元素
        List<EptAttribute> attributes = Optional.ofNullable(value.getAttributes()).map(t -> t.stream().filter(EptAttribute::isShow).filter(t1 -> !t1.getType().equals("d-image")).collect(Collectors.toList())).orElse(Collections.emptyList());
        if (attributes.isEmpty()) return func.apply(Collections.emptyList());
        // 渲染各个子组件
        try {
            // 最大允许的尺寸
            int maxSize = (canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight()) * 2;
            // 设备颜色
            String deviceColor = canvas.getDeviceColor();
            Map<String, Object> obj = Optional.ofNullable(canvas.getGoodsId()).map(t -> goodsMapper.selectOne(new LambdaQueryWrapper<EptGoods>().eq(EptGoods::getGoodsId, canvas.getGoodsId()))).map(goodsUtils::goodsExpands).orElse(new HashMap<>());
            List<EptTemplateBytes> templateBytes;
            if (obj.size() == 0) {
                templateBytes = ImageDrawUtils.drawElements(attributes, maxSize, deviceColor);
            } else {
                templateBytes = ImageDrawUtils.drawShareElements(attributes, maxSize, deviceColor);
                templateBytes.addAll(ImageDrawUtils.drawDynamicElements(attributes, obj, maxSize, deviceColor));
            }
            return func.apply(templateBytes);
        } finally {
            System.gc();
        }
    }

    /**
     * 模版预览
     *
     * @param value 模版json数据
     */
    @SneakyThrows
    @Override
    public <T> T viewTemplate(@NotNull(message = "template not be null!") @Valid EptTemplateJson value, Function<BufferedImage, T> func) {
        List<EptTemplateBytes> renderTemplate = renderTemplate(value, t -> t);
        if (renderTemplate.size() == 0) func.apply(null);
        EptCanvas canvas = value.getStage();
        BufferedImage cache;
        //TODO 将各个子组件绘制到画布上
        if ("0".equals(canvas.getType())) {
            cache = bitEffect(renderTemplate, canvas.getDeviceColor(), canvas.getWidth(), canvas.getHeight(), t -> t);
        } else {
            cache = rgbEffect(renderTemplate, canvas.getWidth(), canvas.getHeight(), t -> t);
        }
        return func.apply(cache);
    }

    /**
     * @param bytes  数据源
     * @param width  宽
     * @param height 高
     * @param func   回调
     */
    @Override
    public <T> T rgbEffect(List<EptTemplateBytes> bytes, int width, int height, Function<BufferedImage, T> func) {
        BufferedImage image = ImageUtils.createWhiteBufferImage(width, height);
        if (bytes == null || bytes.size() == 0) return func.apply(image);

        Graphics2D g2d = image.createGraphics();

        for (EptTemplateBytes t : bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).toArray(EptTemplateBytes[]::new)) {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();
            g2d.drawImage(buffer, x, y, tWidth, tHeight, null);
        }
        g2d.dispose();
        return func.apply(image);
    }

    /**
     * @param renderCache 渲染缓存
     * @param tags        价签
     * @param mGoods      商品
     */
    @Override
    public void rgbTagUpgrade(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, Map<String, Object>> mGoods) {
        if (renderCache == null) {
            log.warn("[RGB] 渲染缓存为null");
            return;
        }
        if (tags == null || tags.size() == 0) {
            log.warn("[RGB] 下发价签列表为[]");
            return;
        }
        if (mGoods == null) {
            log.warn("[RGB] 绑定商品为null");
            return;
        }
        final String pre = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;
        final int width = renderCache.getWidth();
        final int height = renderCache.getHeight();
        // 最大允许的尺寸
        final int maxSize = Math.max(width, height) * 2;
        final String deviceColor = renderCache.getDeviceColor();
        // 动态组件
        final List<EptAttribute> elements = renderCache.getAttributes();
        // 静态组件
        final List<EptTemplateBytes> list = renderCache.getTemplateBytes();
        // 按商品分组
        for (Map.Entry<Long, List<EptPriceTag>> entry : tags.stream().collect(Collectors.groupingBy(EptPriceTag::getGoodsId)).entrySet()) {
            Map<String, Object> obj = mGoods.get(entry.getKey());
            // 商品数据为空
            if (obj == null || obj.isEmpty()) {
                continue;
            }
            try {
                List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawDynamicElements(elements, obj, maxSize, deviceColor);
                templateBytes.addAll(list);
                // 生成预览图
                BufferedImage cache = rgbEffect(templateBytes, width, height, t -> t);
                for (EptPriceTag tag : entry.getValue()) {
                    String uri = pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), tag.getTagId(), ImageDrawUtils.IMAGE_JPEG_FORMAT, cache, VanvConfig.getProfile());
                    //TODO 设置预览图片，更新修改标志
                    LambdaUpdateWrapper<EptPriceTag> wrapper = new LambdaUpdateWrapper<EptPriceTag>().set(EptPriceTag::getVLast, tag.getVLast() + 1).set(EptPriceTag::getImgSrc, uri).eq(EptPriceTag::getTagId, tag.getTagId());
                    if (priceTagMapper.update(null, wrapper) == 0) {
                        log.error("RGB [{}] 更新失败", tag.getTagCode());
                    }
                }
            } catch (WriterException e) {
                throw new CustomException("render template error");
            }
        }
    }

    /**
     * @param column 条件列名
     * @param val    参数值
     */
    @Override
    public List<EptPriceTag> relationTagList(SFunction<EptPriceTag, ?> column, Object val) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTemplateId, EptPriceTag::getStationId, EptPriceTag::getGoodsId, EptPriceTag::getTagResolution, EptPriceTag::getVLast).eq(column, val);
        List<EptPriceTag> tags = priceTagMapper.selectList(wrapper);
        return tags == null ? new ArrayList<>() : tags;
    }

    /**
     * @param tags 价签列表
     */
    @Override
    public Map<Long, Map<String, Object>> relationGoodsList(List<EptPriceTag> tags) {
        if (tags == null || tags.size() == 0) return new HashMap<>();
        // 所有商品的ID
        List<Long> list = tags.stream().map(EptPriceTag::getGoodsId).distinct().collect(Collectors.toList());
        // 查询商品
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(list.size() == 1, EptGoods::getGoodsId, list.get(0)).in(list.size() > 1, EptGoods::getGoodsId, list);
        List<EptGoods> goods = goodsMapper.selectList(wrapper);
        if (goods == null || goods.size() == 0) {
            log.info("[QUEUE] 没有相关的商品 {}", tags);
            return null;
        }
        // 查询商品扩展属性
        List<EptGoodsExpand> expands = goodsExpandService.lambdaQuery().eq(list.size() == 1, EptGoodsExpand::getGoodsId, list.get(0)).in(list.size() > 1, EptGoodsExpand::getGoodsId, list).list();
        // 相关的扩展属性值
        Map<Long, Map<Long, String>> mExpands = Optional.ofNullable(expands).map(object -> object.stream().collect(Collectors.groupingBy(EptGoodsExpand::getGoodsId)).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, t -> t.getValue().stream().filter(t1 -> t1.getFieldId() != null).collect(Collectors.toMap(EptGoodsExpand::getFieldId, t1 -> StringUtils.isBlank(t1.getValue()) ? " " : t1.getValue(), (v1, v2) -> v1))))).orElse(new HashMap<>());
        // 商品属性
        final List<String> strings = goodsUtils.goodsFields();
        // 商品扩展属性
        final Map<String, Long> expandFields = goodsUtils.goodsExpandFields(goods.get(0).getDeptId());

        return goods.stream().collect(Collectors.toMap(EptGoods::getGoodsId, eptGoods -> {
            Map<String, Object> obj = new HashMap<>();
            obj.put("goodsId", eptGoods.getGoodsId());
            obj.put("deptId", eptGoods.getDeptId());
            for (String t : strings) {
                // 方法名
                String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
                // 赋值
                obj.put(t, ReflectUtil.invoke(eptGoods, method));
            }
            Map<Long, String> eptGoodsExpands = mExpands.get(eptGoods.getGoodsId());
            // 此商品扩展属性有值
            if (eptGoodsExpands != null) {
                for (Map.Entry<String, Long> entry : expandFields.entrySet()) {
                    // 匹配字段ID
                    if (eptGoodsExpands.containsKey(entry.getValue())) {
                        obj.put(entry.getKey(), eptGoodsExpands.get(entry.getValue()));
                    }
                }
            }
            return obj;
        }, (v1, v2) -> v1));
    }

    /**
     * 价签最终显示效果
     *
     * @param bytes 数据源
     * @param color 设备颜色
     */
    @Override
    public <T> T bitEffect(List<EptTemplateBytes> bytes, String color, int width, int height, Function<BufferedImage, T> func) {
        BufferedImage image = ImageUtils.createWhiteBufferImage(width, height);
        if (bytes == null || bytes.size() == 0) return func.apply(image);

        // 颜色
        final ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(color);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (244 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;
        // 红色
        final int red = (255 << 24) + (255 << 16);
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
                        image.setRGB(offsetX, offsetY, black);// 提取黑色
                    } else if (near == 1) {
                        image.setRGB(offsetX, offsetY, red);// 提取红色/黄色
                    } else {
                        image.setRGB(offsetX, offsetY, white);
                    }
                }
            }
        }
        return func.apply(image);
    }

    /**
     * @param tag   价签信息
     * @param goods 商品信息
     * @param num   基站编号
     * @param img   传输图像
     */
    @Override
    public void sendQueue(EptPriceTag tag, Map<String, Object> goods, String num, String img) {
        if (/*true || */goods == null || tag == null) {
            return;
        }
        EptSendQueue queue = new EptSendQueue();
        // 队列ID
        long queueId = StrUtils.snowId();
        queue.setQueueId(queueId);
        // 任务ID
        queue.setPacketSn(StrUtils.shortId());
        // 签编码
        queue.setTagCode(tag.getTagCode());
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
        queue.setDeptId((Long) goods.get("deptId"));
        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setResolutionId(tag.getTagResolution());

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", tag.getTagCode(), goods.get("goodsName"));
            return;
        }
        // 构建下发数据
        TagQueue topic = new TagQueue(tag.getTagCode());
        // 任务ID
        topic.setQueueId(String.valueOf(queueId));
        // 标识
        topic.setPacketSn(queue.getPacketSn());
        // 基站编号
        topic.setStationNum(num);
        // 下发图片
        topic.setImageStr(img);
        // 发送标识
        topic.setStatus((byte) 0);

        redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + queueId, topic, 1, TimeUnit.HOURS);

        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptPriceTag::getTagId).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).eq(EptPriceTag::getTagId, tag.getTagId());
        // 判断价签是否在线
        if (priceTagMapper.selectCount(wrapper) > 0) {
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue))) {
                // 设置状态为更新中
                queueService.lambdaUpdate().set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getStatus, QueueStatus.SENDING).eq(EptSendQueue::getQueueId, queueId).update();
                log.info("[TASK] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
                String tagCode = topic.getTagCode();
                if (redisCacheService.increment(RedisKey.TAG_COUNT + tagCode)) {
                    log.info("[TASK] 价签:{} 下发次数加入redis统计", tagCode);
                }
            } else {
                // 消息发送失败
                queueService.lambdaUpdate().set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getErr, QueueError.NOT_SEND).eq(EptSendQueue::getQueueId, queueId).update();
                log.error("[TASK] 价签刷新下发失败: {}", topic);
            }
        } else {
            // 价签不在线
            queueService.lambdaUpdate().set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getErr, QueueError.OFFLINE).eq(EptSendQueue::getQueueId, queueId).update();
        }
    }

    /**
     * @param renderCache 渲染缓存
     * @param tags        价签
     * @param mGoods      商品
     */
    @Override
    public void renderQueue(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, Map<String, Object>> mGoods) {
        if (renderCache == null) {
            log.warn("[QUEUE] 渲染缓存为null");
            return;
        }
        if (tags == null || tags.size() == 0) {
            log.warn("[QUEUE] 下发价签列表为[]");
            return;
        }
        if (mGoods == null) {
            log.warn("[QUEUE] 绑定商品为null");
            return;
        }
        final int width = renderCache.getWidth();
        final int height = renderCache.getHeight();
        // 最大允许的尺寸
        final int maxSize = Math.max(width, height) * 2;
        final String deviceColor = renderCache.getDeviceColor();
        // 动态组件
        final List<EptAttribute> elements = renderCache.getAttributes();
        // 静态组件
        final List<EptTemplateBytes> list = renderCache.getTemplateBytes();
        // 查询基站
        final Map<Long, EptStation> mStation = relationStationList(tags);
        // 旋转角度
        final int degree = degree(renderCache.getResolution());
        // 按商品分组
        for (Map.Entry<Long, List<EptPriceTag>> entry : tags.stream().collect(Collectors.groupingBy(EptPriceTag::getGoodsId)).entrySet()) {
            Map<String, Object> obj = mGoods.get(entry.getKey());
            // 商品数据为空
            if (obj == null || obj.isEmpty()) {
                continue;
            }
            // 异步渲染并下发
            executorService.schedule(() -> {
                // 所有关联价签
                List<EptPriceTag> values = entry.getValue();
                try {
                    List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawDynamicElements(elements, obj, maxSize, deviceColor);
                    templateBytes.addAll(list);
                    Map<Long, EptRenderResult> map = extractPixels(templateBytes, width, height, degree, deviceColor, values.stream().map(EptPriceTag::getTagId).collect(Collectors.toList()).toArray(Long[]::new));
                    if (map.size() == 0) return;
                    // 下发
                    for (EptPriceTag tag : values) {
                        EptRenderResult r = map.get(tag.getTagId());
                        if (r != null) {
                            EptPriceTag t = new EptPriceTag();
                            t.setTagId(tag.getTagId());
                            t.setImgSrc(r.getSrc());
                            if (priceTagMapper.updateById(t) > 0) {
                                if (!mStation.containsKey(tag.getStationId())) {
                                    log.error("[QUEUE] {} 价签未绑定基站", tag.getTagCode());
                                    continue;
                                }
                                String num = mStation.get(tag.getStationId()).getStationNum();
                                sendQueue(tag, obj, num, r.getPhoto());
                            } else {
                                log.error("[QUEUE] {} 价签更新失败", tag.getTagCode());
                            }
                        }
                    }
                } catch (WriterException e) {
                    throw new CustomException("render template error");
                }
            }, 100, TimeUnit.MILLISECONDS);
        }
    }


    /**
     * @param tags 价签
     */
    @Override
    public void batchGroupQueue(List<EptPriceTag> tags) {
        if (tags == null || tags.size() == 0) {
            log.warn("[BEFORE QUEUE] 没有传入价签");
            return;
        }
        executorService.schedule(() -> {
            // 价签分组
            Map<Long, List<EptPriceTag>> group = tags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
            // 商品详情
            Map<Long, Map<String, Object>> mGoods = relationGoodsList(tags);
            try {
                for (Map.Entry<Long, List<EptPriceTag>> entry : group.entrySet()) {
                    Long id = entry.getKey();
                    LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<EptTemplate>().select(EptTemplate::getTemplateData, EptTemplate::getTemplateResolution).eq(EptTemplate::getTemplateId, id);
                    EptTemplate template = templateMapper.selectOne(wrapper);
                    if (template == null) {
                        log.warn("[GOODS QUEUE] 未知的模版ID {}", id);
                        continue;
                    }
                    EptTemplateJson value = JSONObject.parseObject(template.getTemplateData(), EptTemplateJson.class);
                    EptCanvas canvas = value.getStage();
                    // 最大允许的尺寸
                    int maxSize = (canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight()) * 2;
                    List<EptAttribute> attributes = value.getAttributes();
                    List<EptAttribute> elementList = attributes.stream().filter(t -> !t.getType().contains("d-")).collect(Collectors.toList());
                    // 静态组件
                    try {
                        List<EptTemplateBytes> eptTemplateBytes = ImageDrawUtils.drawElements(elementList, maxSize, canvas.getDeviceColor());
                        // 动态元素
                        attributes = Optional.ofNullable(value.getAttributes()).map(t -> t.stream().filter(EptAttribute::isShow).filter(t1 -> t1.getType().contains("d-")).collect(Collectors.toList())).orElse(Collections.emptyList());
                        EptRenderCache renderCache = new EptRenderCache(eptTemplateBytes, attributes, canvas.getWidth(), canvas.getHeight(), canvas.getDeviceColor(), template.getTemplateResolution());
                        //TODO 渲染方式
                        if ("0".equals(canvas.getType())) {
                            renderQueue(renderCache, entry.getValue(), mGoods);
                        } else {
                            rgbTagUpgrade(renderCache, entry.getValue(), mGoods);
                        }
                    } catch (WriterException e) {
                        log.error("[GROUP QUEUE]: ", e);
                    }
                }
            } finally {
                System.gc();
            }
        }, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * @param id 模板ID
     */
    @Override
    public EptTemplateJson readCacheTemplate(Long id) {
        String key = RedisKey.TEMPLATE_CACHE + id;
        JSONObject object = redisCacheService.getObjectCache(key);
        if (object == null) {
            EptTemplate value = templateMapper.selectById(id);
            String str = Optional.ofNullable(value).map(EptTemplate::getTemplateData).filter(t -> t.startsWith("{") && t.endsWith("}")).orElse("{}");
            object = JSON.parseObject(str);
            if (object.isEmpty()) {
                throw new CustomException("not found template [" + id + "] data");
            }
            redisCacheService.setObjectCache(key, object);
        }
        return object.toJavaObject(EptTemplateJson.class);
    }
}