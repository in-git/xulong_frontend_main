package com.vanvov.modules.common.queue;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.SnakeRGB;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.mqtt.client.MqttService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@AllArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SendServiceImpl implements SendService {
    private final EptTemplateMapper templateMapper;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final RedisCacheService redisCacheService;

    /**
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    @Override
    public synchronized void sendTagImage(EptGoods goods, EptPriceTag tag, String num, String img) {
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
     * @param id    价签ID
     * @param image 渲染图片
     */
    @Override
    public String tagFile(Long id, BufferedImage image) {
        // 相对路径
        String relativePath = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), id, "png", image, VanvConfig.getProfile());
        // 拼接前缀
        return VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
    }

    /**
     * @param id     价签ID
     * @param bytes  源图
     * @param width  渲染宽度
     * @param height 渲染高度
     * @param degree 旋转
     * @param color  抖动颜色
     */
    @Override
    public String extractPixels(Long id, List<EptTemplateBytes> bytes, int width, int height, int degree, String color) {
        // 翻转
        final boolean rotate = degree != 0;
        // 颜色
        final SnakeRGB.SnakeColor snakeColor = SnakeRGB.str2snakeColor(color);
        // 查找基色
        final SnakeRGB.RGBTriple[] triples = new SnakeRGB.RGBTriple[]{new SnakeRGB.RGBTriple(0, 0, 0), new SnakeRGB.RGBTriple(255, (snakeColor.ordinal() == 1) ? 0 : 255, 0)};
        // 白色
        final int white = (255 << 24) | (255 << 16) | (255 << 8) | 255;
        // 透明画布
        BufferedImage[] cache = new BufferedImage[2];
        for (int i = 0; i < cache.length; i++) {
            cache[i] = ImageUtils.createAlphaBufferImage(rotate ? height : width, rotate ? width : height);
        }
        bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> {
            BufferedImage buffer = t.getBuffer();
            String type = t.getType();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();

            if (type.contains("image")) {
                BufferedImage[] temp = new BufferedImage[2];
                for (int i = 0; i < temp.length; i++) {
                    temp[i] = ImageUtils.createAlphaBufferImage(tWidth, tHeight);
                }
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
                        byte near = SnakeRGB.findNearestColor(new SnakeRGB.RGBTriple(rx, gx, bx), triples);
                        for (int index = 0; index < 2; index++) {
                            if (index == 0) {
                                temp[index].setRGB(i, j, near == 0 ? rgb : white);// 提取黑色
                            } else {
                                temp[index].setRGB(i, j, near == 0 ? white : rgb);// 提取红/黄白
                            }
                        }
                    }
                }
                for (int index = 0; index < temp.length; index++) {
                    // 缩放
                    temp[index] = ImageUtils.imageScale(temp[index], t.getWidth(), t.getHeight());
                    float ratio = ImageDrawUtils.colorRatio(temp[index]);
                    if (ratio < 0.85) {
                        long t1 = System.currentTimeMillis();
                        SnakeRGB.floydSteinberg(temp[index], temp[index], index == 0 ? SnakeRGB.SnakeColor.BLACK_WITHE : snakeColor);
                        log.info("[QUEUE] {}% 抖动耗时:{}ms w:{} h:{}", ratio * 100, System.currentTimeMillis() - t1, temp[index].getWidth(), temp[index].getHeight());
                    }
                    for (int i = 0; i < t.getWidth(); i++) {
                        for (int j = 0; j < t.getHeight(); j++) {
                            int offsetX = rotate ? (y + j) : (x + i);
                            int offsetY = rotate ? (width - i - 1 - x) : (y + j);
                            if (offsetX >= cache[index].getWidth() || offsetY >= cache[index].getHeight()) continue;
                            int rgb = temp[index].getRGB(i, j);
                            cache[index].setRGB(offsetX, offsetY, rgb);
                        }
                    }
                }
            } else {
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
                        // 灰度 int avg = (rx + gx + bx) / 3; int gray = (ax << 24) | (avg << 16) | (avg << 8) | avg;
                        // 坐标偏移量
                        int offsetX = rotate ? (y + j) : (x + i);
                        int offsetY = rotate ? (width - i - 1 - x) : (y + j);
                        // 颜色近似值
                        byte near = SnakeRGB.findNearestColor(new SnakeRGB.RGBTriple(rx, gx, bx), triples);
                        for (int index = 0; index < 2; index++) {
                            if (offsetX >= cache[index].getWidth() || offsetY >= cache[index].getHeight()) continue;
                            if (index == 0) {
                                cache[index].setRGB(offsetX, offsetY, near == 0 ? rgb : white);// 提取黑色
                            } else {
                                cache[index].setRGB(offsetX, offsetY, near == 0 ? white : rgb);// 提取红/黄白
                            }
                        }
                    }
                }
            }
        });
        String pre = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < cache.length; i++) {
            BufferedImage image = cache[i];
            // 画布
            BufferedImage t = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
            // 画笔
            Graphics2D g2d = t.createGraphics();
            // 背景色
            g2d.setColor(Color.WHITE);
            // 填充画布
            g2d.fillRect(0, 0, image.getWidth(), image.getHeight());
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int rgb = image.getRGB(x, y);
                    // 透明/白色
                    if (((rgb >> 24) & 0xff) == 0 || rgb == -1) continue;
                    // 红色
                    // int rx = (rgb >> 16) & 0xff;
                    // 绿色
                    // int gx = (rgb >> 8) & 0xff;
                    // 蓝色
                    // int bx = rgb & 0xff;
                    // 灰度
                    // int avg = (rx + gx + bx) / 3;
                    t.setRGB(x, y, rgb);
                }
            }
            // 释放画笔
            g2d.dispose();
            String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), String.format("%s_%d", id, i + 1), ImageDrawUtils.IMAGE_FORMAT, t, VanvConfig.getProfile());
            builder.append(pre).append(str).append("#");
        }
        // 移除末尾的#号
        return builder.substring(0, builder.length() - 1);
    }

    /**
     * @param templateId 模板ID
     */
    @Override
    public EptTemplateJson readCacheTemplate(Long templateId) {
        String key = RedisKey.TEMPLATE_CACHE + templateId;
        JSONObject object = redisCacheService.getObjectCache(key);
        if (object == null) {
            EptTemplate value = templateMapper.selectById(templateId);
            String str = Optional.ofNullable(value).map(EptTemplate::getTemplateData).filter(t -> t.startsWith("{") && t.endsWith("}")).orElse("{}");
            object = JSON.parseObject(str);
            if (object.isEmpty()) {
                throw new CustomException("not found template [" + templateId + "] data");
            }
            redisCacheService.setObjectCache(key, object);
        }
        return object.toJavaObject(EptTemplateJson.class);
    }
}