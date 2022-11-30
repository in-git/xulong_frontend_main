package com.vanvov.quartz.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vanvov.common.constant.TopicConstants;
import com.vanvov.modules.sendqueue.bo.PriceTagUpdate;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @description: 下发队列
 * @author: Mao
 * @create: 2021-10-12 15:19
 */
@Component("sendQueueTask")
public class SendQueueTask {

    @Autowired
    private IEptSendQueueService sendQueueService;

    @Autowired
    private MqttService mqttService;

    /**
     * 先查看是否有在更新中的数据<br/>
     * 如果有，且timeout为0，终止<br/>
     * 如果有，且更新时间超过timeout，更新此条为超时，进行下一条的发送<br/>
     * 如果没有，直接进行下一条的发送
     *
     * @param timeout 超时时间（分钟数）
     * @param times   超时次数
     * @remark Added by zsj on Oct 21，2022 Fri 09:12
     * 下发新的（价签更新）任务后，下发队列会阻塞，当发现有在处理当中的更新任务的时候，此新任务就循环等待（重试次数会每隔一个轮训时间递增1），直到超时或者更新当中的任务已经完成，而且，遵守FIFO策略而形成的所有排队都处理完才会处理当前任务。
     */
    public void send(Integer timeout, Integer times) {
//        //EptSendQueue one = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).one();
//        // 切换为启用EptSendQueueServiceImpl.saveSendQueue()的屏蔽段将导致原上一句可能返回多条记录而出错，现修改为（Oct 25, 2022 Tue 10:49/11:18）：
//        EptSendQueue one = null;
//        List<EptSendQueue> lstEptSendQueue = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).list();
//        if (CollUtil.isNotEmpty(lstEptSendQueue)) {
//            one = lstEptSendQueue.get(0);
//        }
//
//        // 如果存在正在更新的数据
//        if (one != null) {
//            if (timeout == 0) { //若（当前下发数据）指定为不作任何延时等待，则直接返回
//                return;
//            }
//
//            long overtime = DateUtil.between(one.getSendTime(), DateTime.now(), DateUnit.MINUTE);
//
//            if (overtime > timeout * times) {
//                one.setStatus(QueueStatus.OVERDUE.getVal());
//                sendQueueService.updateById(one);
//            } else {
//                int nowtimes = Optional.ofNullable(one.getRetryTimes()).orElse(0);
//
//                if (overtime / timeout == nowtimes + 1) { //设3分钟2轮，则4分钟的时候触发了重发一次
//                    one.setRetryTimes(nowtimes + 1);
//                    sendQueueService.updateById(one);
//                    mqttService.send(TopicConstants.PRICE_TAG_UPDATE, one.getSendJson());
//                }
//
//                return;
//            }
//        }
//
//        // 进行下一条发送（找创建时间最旧且为待更新的）
//        EptSendQueue sendQueue = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.TODO.getVal())
//                .orderByAsc(EptSendQueue::getQueueId).last(" limit 1 ").one();
//
//        if (sendQueue != null) {
//            String sendJson = sendQueue.getSendJson();
//
//            mqttService.send(TopicConstants.PRICE_TAG_UPDATE, sendJson);
//            sendQueue.setSendTime(new Date());
//            sendQueue.setStatus(QueueStatus.UPDATING.getVal());
//            sendQueueService.updateById(sendQueue);
//        }

        //Nov 08, 2022 Tue 15:01 ......

        if (timeout != 0) {
            List<EptSendQueue> lstQueueUpdating = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).list();

            if (CollUtil.isNotEmpty(lstQueueUpdating)) {
                for (EptSendQueue queueLocal : lstQueueUpdating) {
                    long overtime = DateUtil.between(queueLocal.getSendTime(), DateTime.now(), DateUnit.MINUTE);

                    if (overtime > timeout * times) {
                        queueLocal.setStatus(QueueStatus.OVERDUE.getVal());
                    } else {
                        int nowtimes = Optional.ofNullable(queueLocal.getRetryTimes()).orElse(0);

                        if (overtime / timeout == nowtimes + 1) { //...
                            queueLocal.setRetryTimes(nowtimes + 1);
                            //mqttService.send(TopicConstants.PRICE_TAG_UPDATE, queueLocal.getSendJson()); //有必要再发（并没有新建队列行记录）[Nov 14, 2022 Mon，周例会反映同一价签短时间内下发多次的问题]
                        }
                    }
                }

                sendQueueService.updateBatchById(lstQueueUpdating);
            }
        }

        QueryWrapper<EptSendQueue> wrapperToUpdate = new QueryWrapper<>();
        wrapperToUpdate.eq("status", QueueStatus.TODO.getVal());
        List<EptSendQueue> lstQueuesToUpdate = sendQueueService.getBaseMapper().selectList(wrapperToUpdate);

        if (CollUtil.isNotEmpty(lstQueuesToUpdate)) {
            for (EptSendQueue queueLocal : lstQueuesToUpdate) {

                PriceTagUpdate eptUpdate = JSONUtil.toBean(queueLocal.getSendJson(), PriceTagUpdate.class);
                mqttService.send(TopicConstants.getEPTUpdateTopicByStationNum(eptUpdate.getStationNum()), queueLocal.getSendJson());
                queueLocal.setSendTime(new Date());
                queueLocal.setStatus(QueueStatus.UPDATING.getVal());
            }

            sendQueueService.updateBatchById(lstQueuesToUpdate);
        }
    }

    /**
     * 超过多少小时就已过期
     *
     * @param hours
     */
    public void overdue(Integer hours) {
        DateTime safe = DateUtil.offsetHour(DateTime.now(), -1 * hours);
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.OVERDUE.getVal())
                .eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal()).lt(EptSendQueue::getSendTime, safe).update();
    }
}
