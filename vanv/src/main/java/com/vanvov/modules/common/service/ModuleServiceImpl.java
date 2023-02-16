package com.vanvov.modules.common.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.utils.CommonUtils;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.*;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.mqtt.client.MqttService;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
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

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    private final CommonUtils commonUtils;

    private final GoodsUtils goodsUtils;

    /**
     * @param column 条件列名
     * @param val    参数值
     */
    private List<EptPriceTag> tagList(SFunction<EptPriceTag, ?> column, Object val) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTemplateId, EptPriceTag::getStationId, EptPriceTag::getGoodsId, EptPriceTag::getTagResolution).eq(column, val);
        return priceTagMapper.selectList(wrapper);
    }

    /**
     * @param id     价签ID
     * @param bytes  图源
     * @param width  宽度
     * @param height 高度
     * @param degree 翻转
     * @param color  颜色
     */
    @Override
    public String[] extractPixels(Long id, List<EptTemplateBytes> bytes, int width, int height, int degree, String color) {
        if (bytes == null || bytes.size() == 0) return new String[0];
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
                    if (offsetX_0 <= width && offsetY_0 <= height) {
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
        String relativePath = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), id, ImageDrawUtils.IMAGE_FORMAT, image, VanvConfig.getProfile());
        String src = pre + relativePath;

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < cache.length; i++) {
            String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), String.format("%s_%d", id, i + 1), ImageDrawUtils.IMAGE_FORMAT, cache[i], VanvConfig.getProfile());
            builder.append(pre).append(str);
            if (i < cache.length - 1) {
                builder.append("#");
            }
        }
        return new String[]{src, builder.toString()};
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
        List<EptElement> elementList = Optional.ofNullable(value.getTemplateList()).orElse(Collections.emptyList());
        if (elementList.isEmpty()) return func.apply(Collections.emptyList());
        // 渲染各个子组件
        try {
            // 最大允许的尺寸
            int maxSize = (canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight()) * 2;
            List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(elementList, maxSize, canvas.getDeviceColor());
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
        // 将各个子组件绘制到画布上
        BufferedImage cache = tagEffect(renderTemplate, canvas.getDeviceColor(), canvas.getWidth(), canvas.getHeight(), t -> t);
        return func.apply(cache);
    }

    /**
     * 价签最终显示效果
     *
     * @param bytes 数据源
     * @param color 设备颜色
     */
    @Override
    public <T> T tagEffect(List<EptTemplateBytes> bytes, String color, int width, int height, Function<BufferedImage, T> func) {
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
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    @Override
    public synchronized void sendQueue(EptGoods goods, EptPriceTag tag, String num, String img) {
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
        queue.setStatus(QueueStatus.READY.getValue());
        // 下发条码
        queue.setBarCode(goods.getBarCode());
        // 下发商品ID
        queue.setGoodsId(goods.getGoodsId());
        // 下发商品名称
        queue.setGoodsName(goods.getGoodsName());
        // 商品零售价
        queue.setRetailPrice(goods.getRetailPrice());
        // 下发的门店
        queue.setDeptId(goods.getDeptId());
        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setResolutionId(tag.getTagResolution());

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", tag.getTagCode(), goods.getGoodsName());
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
        if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue))) {
            // 设置状态为更新中
            queueService.lambdaUpdate().set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getStatus, QueueStatus.SENDING.getValue()).eq(EptSendQueue::getQueueId, queueId).update();
            log.info("[TASK] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
            String tagCode = topic.getTagCode();
            if (redisCacheService.increment(RedisKey.TAG_COUNT + tagCode)) {
                log.info("[TASK] 价签:{} 下发次数加入redis统计", tagCode);
            }
        } else {
            log.error("[TASK] 价签刷新下发失败: {}", topic);
        }
    }

    /**
     * @param renderCache 渲染缓存
     * @param tags        下发价签
     * @param mGoods      相关桑皮
     */
    @Override
    public void templateQueue(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, EptGoods> mGoods) {
        if (renderCache == null) {
            log.warn("[QUEUE] 渲染缓存为null");
            return;
        }
        if (tags == null || tags.size() == 0) {
            log.warn("[QUEUE] 下发价签为空");
            return;
        }
        if (mGoods == null || mGoods.size() == 0) {
            log.warn("[QUEUE] 价签都未绑定商品");
            return;
        }
        // 最大允许的尺寸
        final int width = renderCache.getWidth();
        final int height = renderCache.getHeight();
        final int maxSize = Math.max(width, height) * 2;
        final String deviceColor = renderCache.getDeviceColor();
        final List<EptElement> elements = renderCache.getElements();
        final List<EptTemplateBytes> list = renderCache.getTemplateBytes();
        final Map<Long, String> mStation = commonUtils.stationsMap(tags);
        final int degree = commonUtils.degree(renderCache.getResolution());
        executorService.schedule(() -> tags.stream().filter(t -> mGoods.containsKey(t.getGoodsId())).forEach(t -> {
            EptGoods goods = mGoods.get(t.getGoodsId());
            Map<String, Object> obj = goodsUtils.goodsExpands(goods);
            try {
                List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawDynamicElements(elements, obj, maxSize, deviceColor);
                templateBytes.addAll(list);
                String[] strings = extractPixels(t.getTagId(), templateBytes, width, height, degree, deviceColor);
                if (strings.length == 0) return;
                EptPriceTag tag = new EptPriceTag();
                tag.setTagId(t.getTagId());
                tag.setImgSrc(strings[0]);

                if (priceTagMapper.updateById(tag) == 0) {
                    log.error("[QUEUE] {} 价签更新失败", t.getTagCode());
                    return;
                }
                if (!mStation.containsKey(t.getStationId())) {
                    log.error("[QUEUE] {} 价签未绑定基站", t.getTagCode());
                    return;
                }
                String num = mStation.get(t.getStationId());
                sendQueue(goods, t, num, strings[1]);
            } catch (WriterException e) {
                throw new CustomException("渲染价签错误");
            }
        }), 100, TimeUnit.MILLISECONDS);
    }

    /**
     * @param renderCache 渲染缓存
     * @param id          模版id
     */
    @Override
    public void templateQueue(EptRenderCache renderCache, Long id) {
        List<EptPriceTag> tags = tagList(EptPriceTag::getTemplateId, id);
        Map<Long, EptGoods> mGoods = commonUtils.goodsMap(tags);
        templateQueue(renderCache, tags, mGoods);
    }

    /**
     * 分组渲染
     *
     * @param mGoods 商品数据
     * @param group  价签
     */
    private void groupQueue(Map<Long, EptGoods> mGoods, Map<Long, List<EptPriceTag>> group) {
        if (mGoods == null || mGoods.size() == 0) {
            log.warn("[GROUP QUEUE] 商品为null");
            return;
        }
        if (group == null || group.size() == 0) {
            log.warn("[GROUP QUEUE] 价签为null");
            return;
        }
        // 异步执行
        executorService.schedule(() -> {
            try {
                for (Map.Entry<Long, List<EptPriceTag>> entry : group.entrySet()) {
                    Long id = entry.getKey();
                    //todo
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
                    List<EptElement> elements = value.getTemplateList();
                    List<EptElement> elementList = elements.stream().filter(t -> !t.getType().contains("d-")).collect(Collectors.toList());
                    // 静态组件
                    try {
                        List<EptTemplateBytes> eptTemplateBytes = ImageDrawUtils.drawElements(elementList, maxSize, canvas.getDeviceColor());
                        // 动态元素
                        elements = Optional.ofNullable(value.getTemplateList()).map(t -> t.stream().filter(t1 -> t1.getType().contains("d-")).collect(Collectors.toList())).orElse(Collections.emptyList());
                        EptRenderCache renderCache = new EptRenderCache(eptTemplateBytes, elements, canvas.getWidth(), canvas.getHeight(), canvas.getDeviceColor(), template.getTemplateResolution());
                        // 渲染
                        templateQueue(renderCache, entry.getValue(), mGoods);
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
     * @param goods 相关商品
     */
    @Override
    public void goodsQueue(EptGoods goods) {
        if (goods == null) {
            log.warn("[GOODS QUEUE] 商品为null");
            return;
        }
        List<EptPriceTag> tags = tagList(EptPriceTag::getGoodsId, goods.getGoodsId());
        Map<Long, EptGoods> mGoods = commonUtils.goodsMap(tags);
        Map<Long, List<EptPriceTag>> group = tags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
        groupQueue(mGoods, group);
    }

    /**
     * @param tags 价签
     */
    @Override
    public void bindQueue(List<EptPriceTag> tags) {
        if (tags == null || tags.size() == 0) {
            log.warn("[BIND QUEUE] 价签为null");
            return;
        }
        Map<Long, EptGoods> mGoods = commonUtils.goodsMap(tags);
        Map<Long, List<EptPriceTag>> group = tags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
        groupQueue(mGoods, group);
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