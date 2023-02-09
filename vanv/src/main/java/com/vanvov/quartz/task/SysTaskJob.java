package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.v2.common.mqtt.topic.TagQueue;
import com.vanvov.modules.v2.common.service.RedisCacheService;
import com.vanvov.modules.v2.common.utils.StrUtils;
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

    private final IEptSendQueueService queueService;

    private final RedisCacheService redisCacheService;

    private final MqttService mqttService;

    /**
     * 价签/基站在线时间小于 N分钟前为离线
     *
     * @param minute 分钟
     */
    public void offline(Integer minute) {
        // 默认30分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 30));
        // 正在更新中状态并且时间比 safe 还早
        tagService.lambdaUpdate().set(EptPriceTag::getStatus, OnlineStatus.OFF_LINE.getValue()).lt(EptPriceTag::getLastOnlineTime, safe).update();
        // 当前为在线状态并且时间比 safe 还早
        stationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.OFF_LINE.getValue()).lt(EptStation::getUpdateTime, safe).eq(EptStation::getStatus, OnlineStatus.ON_LINE.getValue()).update();
    }

    /**
     * 价签【下发中】状态的队列下发时间小于 N分钟前为过期
     *
     * @param minute 分钟
     */
    public void overdue(Integer minute) {
        // 默认10分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 10));
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).lt(EptSendQueue::getSendTime, safe).list();
        if (queues == null || queues.size() == 0) return;
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            // 更新状态为已超时
            queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE.getValue()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
            // 超时推送
            String key = String.valueOf(t.getQueueId());
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + key);
            if (topic == null) {
                return;
            }
            // 标识超时
            topic.setStatus((byte) 1);
            // 发送失败
            mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue));
        });
    }

    /**
     * 定时发送未完成的下发任务重新下发
     */
    public void resend() {
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.TODO.getValue()).list();
        if (queues == null || queues.size() == 0) return;
        // 过滤无效的数据
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            String key = String.valueOf(t.getQueueId());
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + key);
            if (topic == null) {
                // 没有对应的下发数据,标记为为已删除
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED.getValue()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            log.info("Job Retry:{} -> 主题：{}  内容:{}", retryTimes, topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
            // 发送失败
            if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            // 更新为已发送
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).set(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).set(EptSendQueue::getSendTime, LocalDateTime.now()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
        });
    }


    private final HashMap<String, JSONObject> files = new HashMap<>();

    /**
     * @param file 读取文件路径
     */
    public synchronized void func(String file) {
        if (StringUtils.isBlank(file)) return;

        if (!files.containsKey(file)) {
            try (InputStream in = (file.equalsIgnoreCase("cache")) ? getClass().getClassLoader().getResourceAsStream("cache.json") : Files.newInputStream(Paths.get(file))) {
                if (in == null) throw new IOException("inputStream is null");

                byte[] bytes = new byte[1024];
                int len;
                StringBuilder builder = new StringBuilder();
                while ((len = in.read(bytes)) != -1) {
                    builder.append(new String(bytes, 0, len));
                }
                String str = builder.toString();
                JSONObject object = JSON.parseObject(str);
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
                topic.setPacketSn(1379);
                topic.setImageStr(photo);
                topic.setStatus((byte) 0);
                topic.setStationNum(num);
                log.info("[FUNC] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                    String tagCode = topic.getTagCode();
                    if (redisCacheService.increment(RedisKey.TAG_COUNT + tagCode)) {
                        log.info("价签:{} 加入redis统计", tagCode);
                    }
                    redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + topic.getTagCode(), topic, 2, TimeUnit.HOURS);
                }
            }
        }
    }
}