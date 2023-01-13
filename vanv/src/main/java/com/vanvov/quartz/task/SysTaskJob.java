package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.v2.common.mqtt.topic.TagSend;
import com.vanvov.modules.v2.common.utils.StrUtils;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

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

    private final IEptPriceTagService tagService;

    private final IEptSendQueueService queueService;

    private final RedisCache redisCache;

    private final MqttService mqttService;

    /**
     * 价签在线时间小于 N分钟前为离线
     *
     * @param minute 分钟
     */
    public synchronized void offline(Integer minute) {
        // 默认30分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 30));
        // 正在更新中状态并且时间比 safe 还早
        tagService.lambdaUpdate().set(EptPriceTag::getStatus, OnlineStatus.OFF_LINE.getValue()).lt(EptPriceTag::getLastOnlineTime, safe).update();
    }

    /**
     * 价签【下发中】状态的队列下发时间小于 N分钟前为过期
     *
     * @param minute 分钟
     */
    public synchronized void overdue(Integer minute) {
        // 默认10分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 10));
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).lt(EptSendQueue::getSendTime, safe).list();
        if (queues == null || queues.size() == 0) return;
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            // 更新状态为已超时
            queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE.getValue()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
            // 超时推送
            String key = String.valueOf(t.getQueueId());
            TagSend topic = redisCache.getCacheObject(key);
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
    public synchronized void resend() {
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.TODO.getValue()).list();
        if (queues == null || queues.size() == 0) return;
        // 过滤无效的数据
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            String key = String.valueOf(t.getQueueId());
            TagSend topic = redisCache.getCacheObject(key);
            if (topic == null) {
                // 没有对应的下发数据,标记为为已删除
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED.getValue()).set(EptSendQueue::getUpdateBy, "SYSTEM").eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            log.info("主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
            // 发送失败
            if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            // 更新为已发送
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).set(EptSendQueue::getStatus, QueueStatus.UPDATING).set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getUpdateBy, "SYSTEM").eq(EptSendQueue::getQueueId, t.getQueueId()).update();
        });
    }

    public synchronized void func() {
        String str = "{\"action\":\"priceTagUpdate\",\"imageStr\":\"http://47.104.145.175:8080/profile/upload/tag/1611268056350777346_1.bmp#http://47.104.145.175:8080/profile/upload/tag/1611268056350777346_2.bmp\",\"packetSn\":60935,\"queueId\":\"1613481917989130240\",\"stationNum\":\"999\",\"status\":0,\"tagCode\":\"12\"}\n";
        TagSend topic = JSON.parseObject(str, TagSend.class);
        topic.setQueueId(String.valueOf(StrUtils.snowId()));
        log.info("主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
        mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue));
    }
}
