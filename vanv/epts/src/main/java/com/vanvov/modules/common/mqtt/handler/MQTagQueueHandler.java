package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 下发处理成功
 * @author: Mao
 * @create: 2021-10-12 14:22
 * @remark
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("eptUpdateReceived")
public class MQTagQueueHandler implements MqttMessageHandler {
    //private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");
    private final static Logger log = LoggerFactory.getLogger("recv-logs");

    private final IEptStationService stationService;

    private final IEptSendQueueService queueService;

    private final RedisCacheService redisCacheService;

    @Override
    public void process(JSONObject jo) {
        log.error("RECV_{} {}", jo.getString("stationNum"), jo);
        Long queueId = jo.getLong("queueId");
        if (queueId == null) {
            log.error("RECEIVED: QUEUE_ID IS NULL. {}", jo);
            return;
        }
        // 更新基站下发次数
        String stationNum = jo.getString("stationNum");
        stationService.lambdaUpdate().setSql("send_times = IFNULL(send_times,0) + 1").eq(EptStation::getStationNum, stationNum).update();
        // 批量推送
        if (jo.containsKey("tags")) {
            List<PriceTagPacket> tags = jo.getObject("tags", new TypeReference<>() {
            });

            for (PriceTagPacket t : tags) {
                // 查询队列ID
                String str = RedisKey.PRICE_TAG_CALL_QUEUE_ID + t.getTagCode() + "_" + t.getPacketSn();
                // 查找关联的QUEUE：tagCode_SN => queueId
                String tQueueId = redisCacheService.getObjectCache(str);
                if (tQueueId == null) {
                    log.error("{} RECEIVED: NOT FOUND QUEUE_ID BY {} {}", stationNum, t.getTagCode(), str);
                    continue;
                }
                // 设置更新中状态
                boolean update = queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATING).eq(EptSendQueue::getQueueId, tQueueId).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.READY).or().eq(EptSendQueue::getStatus, QueueStatus.SENDING)).update();
                log.error("RECV_{} {} {} {}", stationNum, t.getQueueId(), t.getTagCode(), update);
            }
            return;
        }

        String REF_KEY = RedisKey.PRICE_TAG_REF_QUEUE_ID + queueId;
        if (!redisCacheService.hashObject(REF_KEY)) {
            log.error("RECEIVED: QUEUE_ID NOT HASH OBJECT. {}", jo);
            return;
        }
        // 设置更新中状态
        queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATING).eq(EptSendQueue::getQueueId, queueId).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.READY).or().eq(EptSendQueue::getStatus, QueueStatus.SENDING)).update();
        // 删除队列映射价签
        redisCacheService.deleteObject(REF_KEY);
    }
}