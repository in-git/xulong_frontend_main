package com.vanvov.quartz.task;

import cn.hutool.core.lang.Console;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.v2.common.mqtt.topic.TagSend;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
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

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("sysTask")
public class SysTaskJob {

    private final IEptPriceTagService tagService;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    /**
     * 价签在线时间小于 N分钟前为离线
     *
     * @param minute 分钟
     */
    public synchronized void offline(Integer minute) {
        Console.log("价签离线检测 =>", LocalDateTime.now());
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
        Console.log("下发超时检测 =>", LocalDateTime.now());
        // 默认10分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes((minute > 0 ? minute : 10));
        queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE.getValue()).eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).lt(EptSendQueue::getSendTime, safe).update();
    }

    /**
     * 定时发送未完成的下发任务重新下发
     */
    public synchronized void resend() {
        Console.log("队列重发任务 =>", LocalDateTime.now());
        LocalDateTime before = LocalDateTime.now().minusHours(7);
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.TODO.getValue()).ge(EptSendQueue::getSendTime, before).list();
        if (queues == null || queues.size() == 0) return;
        // 过滤无效的数据
        queues.stream().filter(t -> t != null && t.getQueueId() != null).forEach(t -> {
            TagSend topic = null;
            try {
                topic = JSON.parseObject(t.getSendJson(), TagSend.class);
            } catch (Exception e) {
                // 无法解析JSON，设置为已删除
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED.getValue()).set(EptSendQueue::getUpdateBy, "SYSTEM").eq(EptSendQueue::getQueueId, t.getQueueId());
            }
            if (topic == null) return;
            // 记录重发次数
            Integer retryTimes = t.getRetryTimes();
            retryTimes = retryTimes == null ? 0 : retryTimes;
            // 发送失败
            if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) return;
            // 更新为已发送
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).set(EptSendQueue::getStatus, QueueStatus.UPDATING).set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getUpdateBy, "SYSTEM").eq(EptSendQueue::getQueueId, t.getQueueId());
        });
    }
}
