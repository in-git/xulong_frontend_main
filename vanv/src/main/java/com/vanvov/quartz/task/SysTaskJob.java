package com.vanvov.quartz.task;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 定时任务
 * @date 2022/12/15
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("sysTask")
public class SysTaskJob {
    private final IEptResolutionService resolutionService;
    private final IEptStationService stationService;
    private final IEptPriceTagService tagService;
    private final IEptSaasMapService mapService;
    private final IEptSendQueueService queueService;
    private final RedisCacheService redisCacheService;
    private final MqttService mqttService;

    private final HashMap<String, JSONObject> files = new HashMap<>();

    private final ConcurrentHashMap<String, String> mTagsCode = new ConcurrentHashMap<>();

    /**
     * 价签/基站在线时间小于 N分钟前为离线
     *
     * @param minute 分钟
     */
    public void offline(Integer minute) {
        // 默认20分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes(minute > 0 ? minute : 20);
        // 正在更新中状态并且时间比 safe 还早
        tagService.lambdaUpdate().set(EptPriceTag::getStatus, OnlineStatus.OFF_LINE).lt(EptPriceTag::getLastOnlineTime, safe).update();
        // 当前为在线状态并且时间比 safe 还早
        stationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.OFF_LINE).lt(EptStation::getUpdateTime, safe).eq(EptStation::getStatus, OnlineStatus.ON_LINE).update();
    }

    /**
     * 价签【下发中】状态的队列下发时间小于 N分钟前为过期
     *
     * @param minute 分钟
     */
    public void overtime(Integer minute) {
        // 默认10分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 10));
        List<EptSendQueue> queues = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getStatus).lt(EptSendQueue::getSendTime, safe).and(ew -> ew.eq(EptSendQueue::getStatus, QueueStatus.READY).or().eq(EptSendQueue::getStatus, QueueStatus.SENDING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATING)).list();
        if (queues == null || queues.size() == 0) return;
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            // 更新状态为已超时
            if (!queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE).eq(EptSendQueue::getQueueId, t.getQueueId()).update()) {
                return;
            }
            if (QueueStatus.READY.equals(t.getStatus())) {
                return;
            }
            // 读取主题内容
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + t.getQueueId());
            if (topic == null) {
                log.error("Job TIMEOUT ERROR: {} NO_CACHE", t.getTagCode());
                return;
            }
            // 标识超时
            topic.setStatus((byte) 1);
            // 发送超时消息
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                log.info("Job TIMEOUT: {} 价签超时下发: {}", topic.getTagCode(), topic);
            } else {
                log.error("Job TIMEOUT ERROR: {} NOT_SEND", topic.getTagCode());
            }
        });
    }

    /**
     * 定时发送未完成的下发任务重新下发
     */
    public void retry() {
        // 查询未发送成功的队列
        List<EptSendQueue> queues = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getTagCode, EptSendQueue::getDeptId, EptSendQueue::getRetryTimes).eq(EptSendQueue::getStatus, QueueStatus.READY).list();
        if (queues == null || queues.size() == 0) return;
        // 过滤无效的数据
        queues.stream().filter(Objects::nonNull).filter(t -> t.getQueueId() != null).forEach(t -> {
            TagQueue topic = redisCacheService.getHashMap(RedisKey.QUEUE_CACHE, t.getQueueId());
            // 缓存已过期,标记为已被删除
            if (topic == null) {
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED).set(EptSendQueue::getErr, QueueError.CACHE_DELETE).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            long count = tagService.lambdaQuery().select(EptPriceTag::getTagId).eq(EptPriceTag::getTagCode, t.getTagCode()).eq(EptPriceTag::getDeptId, t.getDeptId()).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).count();
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            // 更新重试次数
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).eq(EptSendQueue::getQueueId, t.getQueueId()).set(count == 0, EptSendQueue::getErr, QueueError.OFFLINE).update();
            // 不在线，直接返回
            if (count == 0) return;
            // 推送主题
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                // 设置状态为更新中
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).set(EptSendQueue::getSendTime, LocalDateTime.now()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                log.info("Job Retry:{} -> 主题：{}  内容:{}", retryTimes, topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));

                String sn = topic.getTagCode() + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), t.getTagCode(), 30, TimeUnit.MINUTES);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            } else {
                // 消息发送失败
                queueService.lambdaUpdate().set(EptSendQueue::getErr, QueueError.NOT_SEND).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                log.error("Job Retry: {} 价签刷新下发失败: {}", retryTimes, topic);
            }
        });
    }


    /**
     * @param file 读取文件路径
     */
    public void func(String file) {
        if (StringUtils.isBlank(file)) return;

        if (!files.containsKey(file)) {
            try (InputStream in = (file.equalsIgnoreCase("cache")) ? getClass().getClassLoader().getResourceAsStream("cache.json") : Files.newInputStream(Paths.get(file))) {
                if (in == null) throw new CustomException("[FUNC] inputStream is null");

                byte[] bytes = new byte[1024];
                int len;
                StringBuilder builder = new StringBuilder();
                while ((len = in.read(bytes)) != -1) {
                    builder.append(new String(bytes, 0, len));
                }
                JSONObject object = JSON.parseObject(builder.toString());
                files.put(file, object);
            } catch (IOException e) {
                files.put(file, null);
            }
        }

        if (files.containsKey(file) && files.get(file) != null) {
            JSONObject object = files.get(file);

            String photo = object.getString("photo");

            String num = object.getString("num");
            List<String> id = object.getObject("id", new TypeReference<List<String>>() {
            });

            TagQueue topic;
            for (String s : id) {
                topic = new TagQueue(s);
                topic.setQueueId(StrUtils.snowStr());
                topic.setPacketSn(StrUtils.shortId());
                topic.setImageStr(photo);
                topic.setStatus((byte) 0);
                topic.setStationNum(num);

                if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                    log.info("[FUNC] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                    // 记录价签CODE
                    String tagCode = topic.getTagCode();
                    if (!mTagsCode.containsKey(tagCode)) {
                        redisCacheService.setHashSet(RedisKey.TAG_SET, tagCode);
                        mTagsCode.put(tagCode, DateUtils.dateTime());
                        log.debug("[FUNC] 价签:{} 下发次数加入redis统计", tagCode);
                    }
                    String sn = tagCode + "_" + topic.getPacketSn();
                    // 价签映射队列
                    redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                    // 队列映射价签
                    redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), s, 30, TimeUnit.MINUTES);
                    // 下发次数
                    redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
                } else {
                    log.error("[FUNC] 价签刷新下发失败 {}", topic);
                }
            }
        }
    }

    public void t_func(Long id, String num) {
        EptResolution res = resolutionService.lambdaQuery().select(EptResolution::getWidth, EptResolution::getHeight, EptResolution::getToRotate).eq(EptResolution::getResolutionId, id).one();
        int width = res.getWidth();
        int height = res.getHeight();
        Integer rotate = res.getToRotate();
        int degree = (rotate == null || rotate == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;

        String key = "FUNC_D5E7D1A9BBE1";
        redisCacheService.increment(key, 1, 1);
        int t = redisCacheService.getObjectCache(key);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.RED);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.WHITE);
        // 设置渲染字体
        Font font = new Font("微软雅黑", Font.BOLD, 24);
        g2d.setFont(font);
        String format = String.format("第%03d次", t);
        g2d.drawString(format, width / 2 - 50, height / 2 + 10);
        g2d.dispose();
        if (degree != 0) {
            image = (BufferedImage) ImgUtil.rotate(image, degree);
        }
        // 前置URL
        String pre = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;

        BufferedImage cache1 = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        BufferedImage cache2 = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                if (Color.RED.getRGB() == image.getRGB(i, j)) {
                    cache1.setRGB(i, j, Color.BLACK.getRGB());
                } else {
                    cache1.setRGB(i, j, Color.WHITE.getRGB());
                }
                cache2.setRGB(i, j, Color.WHITE.getRGB());
            }
        }

        String str = pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), key + "_0", ImageDrawUtils.IMAGE_FORMAT, cache1, VanvConfig.getProfile());
        str += "#" + pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), key + "_1", ImageDrawUtils.IMAGE_FORMAT, cache2, VanvConfig.getProfile());

        List<String> list = tagService.lambdaQuery().select(EptPriceTag::getTagCode).eq(EptPriceTag::getTagResolution, id).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).list().stream().map(EptPriceTag::getTagCode).collect(Collectors.toList());

        TagQueue topic;
        for (String s : list) {
            topic = new TagQueue(s);
            topic.setQueueId(StrUtils.snowStr());
            topic.setPacketSn(StrUtils.shortId());
            topic.setImageStr(str);
            topic.setStatus((byte) 0);
            topic.setStationNum(num);

            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                log.info("[FUNC] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                // 记录价签CODE
                String tagCode = topic.getTagCode();
                if (!mTagsCode.containsKey(tagCode)) {
                    redisCacheService.setHashSet(RedisKey.TAG_SET, tagCode);
                    mTagsCode.put(tagCode, DateUtils.dateTime());
                    log.debug("[FUNC] 价签:{} 下发次数加入redis统计", tagCode);
                }
                String sn = tagCode + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), s, 30, TimeUnit.MINUTES);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            } else {
                log.error("[FUNC] 价签刷新下发失败 {}", topic);
            }
        }
    }

    /**
     * 定时消息重推
     */
    public void notice() {
        mapService.noticeRetry();
    }
}