package com.vanvov.quartz.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.v2.common.mqtt.topic.BackstageTopic;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @description: 下发队列
 * @author: Mao
 * @create: 2021-10-12 15:19
 */
@RequiredArgsConstructor
@Component("sendQueueTask")
public class SendQueueTask {

    private final IEptSendQueueService sendQueueService;

    private final MqttService mqttService;

    private final IEptGoodsService goodsService;

    /**
     * 先查看是否有在更新中的数据<br/>
     * 如果有，且timeout为0，终止<br/>
     * 如果有，且更新时间超过timeout，更新此条为超时，进行下一条的发送<br/>
     * 如果没有，直接进行下一条的发送
     *
     * @param timeout 超时时间（分钟数）
     * @param times   超时次数
     */
    public synchronized void send(Integer timeout, Integer times) {

        LocalDateTime time = LocalDateTime.now();
        time = time.minusHours(12);

        // 查询12个小时以内待更新数据
        LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<EptSendQueue>()
                .eq(EptSendQueue::getStatus, QueueStatus.TODO.getVal())
                .ge(EptSendQueue::getSendTime, LocalDateTimeUtil.format(time, "yyyy-MM-dd HH:mm:ss"));

        List<EptSendQueue> list = sendQueueService.list(wrapper);
        list = list == null ? new ArrayList<>() : list;
        if (timeout != 0) {
            // 查询
            List<EptSendQueue> queues = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).list();

            if (queues != null && queues.size() > 0) {

                for (EptSendQueue queue : queues) {

                    long overtime = DateUtil.between(queue.getSendTime(), DateTime.now(), DateUnit.MINUTE);

                    if (overtime > (long) timeout * times) {
                        // 超时标记
                        queue.setStatus(QueueStatus.OVERDUE.getVal());
                    } else {

                        int now = Optional.ofNullable(queue.getRetryTimes()).orElse(0);

                        if (overtime / timeout == now + 1) {
                            queue.setRetryTimes(now + 1);
                            //mqttService.send(TopicConstants.PRICE_TAG_UPDATE, queueLocal.getSendJson()); //有必要再发（并没有新建队列行记录）[Nov 14, 2022 Mon，周例会反映同一价签短时间内下发多次的问题]
                        }
                    }
                }
                sendQueueService.updateBatchById(queues);
            }
        }

        for (EptSendQueue queue : list) {

            BackstageTopic topic = JSON.parseObject(queue.getSendJson(), BackstageTopic.class);
            // 设置已推送状态
            if (mqttService.send(topic.sendAddr(), JSON.toJSONString(topic))) {
                queue.setSendTime(new Date());
                queue.setStatus(QueueStatus.SENDING.getVal());
                sendQueueService.updateById(queue);
            }
        }
    }

    /**
     * 超过多少小时就已过期
     *
     * @param hours 小时
     */
    public void overdue(Integer hours) {
        DateTime safe = DateUtil.offsetHour(DateTime.now(), -1 * hours);
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE.getVal())
                .eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).lt(EptSendQueue::getSendTime, safe).update();
    }
}
