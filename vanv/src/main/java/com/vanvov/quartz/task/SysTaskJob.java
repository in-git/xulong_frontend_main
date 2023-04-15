package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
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

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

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
    private final IEptStationService stationService;
    private final IEptPriceTagService tagService;
    private final IEptSaasMapService mapService;
    private final IEptSendQueueService queueService;
    private final RedisCacheService redisCacheService;
    private final MqttService mqttService;

    private final HashMap<String, JSONObject> files = new HashMap<>();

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
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.READY).list();
        if (queues == null || queues.size() == 0) return;
        // 过滤无效的数据
        queues.stream().filter(Objects::nonNull).forEach(t -> {
            if (t.getQueueId() == null) return;
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + t.getQueueId());
            if (topic == null) {
                // 没有对应的缓存,将数据标记为为已删除
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED).set(EptSendQueue::getErr, QueueError.CACHE_DELETE).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            long count = tagService.lambdaQuery().select(EptPriceTag::getTagId).eq(EptPriceTag::getTagCode, t.getTagCode()).eq(EptPriceTag::getDeptId, t.getDeptId()).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).count();
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            // 更新重试次数
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).eq(EptSendQueue::getQueueId, t.getQueueId()).set(count == 0, EptSendQueue::getErr, QueueError.OFFLINE).update();
            if (count == 0) return;

            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                // // 设置状态为更新中
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).set(EptSendQueue::getSendTime, LocalDateTime.now()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                log.info("Job Retry:{} -> 主题：{}  内容:{}", retryTimes, topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                String tagCode = topic.getTagCode();
                if (redisCacheService.increment(RedisKey.TAG_COUNT + tagCode)) {
                    log.info("Job Retry: 价签:{} 下发次数加入redis统计", tagCode);
                }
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
    public synchronized void func(String file) {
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
                topic.setQueueId(String.valueOf(StrUtils.snowId()));
                topic.setPacketSn(StrUtils.shortId());
                topic.setImageStr(photo);
                topic.setStatus((byte) 0);
                topic.setStationNum(num);

                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + topic.getQueueId(), topic, 30, TimeUnit.MINUTES);
                if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                    log.info("[FUNC] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                    // 记录查询索引
                    String tagCode = topic.getTagCode();
                    redisCacheService.setExpireObjectCache(RedisKey.TAG_FUNC_SN + tagCode + topic.getPacketSn(), topic.getQueueId(), 30, TimeUnit.MINUTES);
                    if (redisCacheService.increment(RedisKey.TAG_COUNT + tagCode)) {
                        log.info("[FUNC] 价签:{} 下发次数加入redis统计", tagCode);
                    }
                } else {
                    log.error("[FUNC] 价签刷新下发失败 {}", topic);
                }
            }
        }
    }

    /**
     * 定时消息重推
     */
    public synchronized void notice() {
        mapService.noticeRetry();
    }
}