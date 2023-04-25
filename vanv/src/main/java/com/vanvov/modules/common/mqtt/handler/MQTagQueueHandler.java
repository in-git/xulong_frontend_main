package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @description: 下发处理成功
 * @author: Mao
 * @create: 2021-10-12 14:22
 * @remark
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("eptUpdateReceived")
public class MQTagQueueHandler implements MqttMessageHandler {
    private final IEptStationService stationService;

    private final IEptSendQueueService queueService;

    private final RedisCacheService redisCacheService;

    private final RedisTemplate redisTemplate;

    @Override
    public void process(JSONObject jo) {
        // TODO
        String queueId = jo.getString("queueId");
        if (redisTemplate.opsForSet().isMember("SRV_SEND", queueId)) {
            redisCacheService.increment("RECV", 1, 1);
        }
        // 查找redis中缓存的内容
        TagQueue queue = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + jo.getLong("queueId"));
        if (queue == null) return;
        // 网关接收次数
        redisCacheService.increment(RedisKey.TAG_FLUSHING + queue.getTagCode());
        // 设置更新中状态
        queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATING).eq(EptSendQueue::getQueueId, queue.getQueueId()).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.READY).or().eq(EptSendQueue::getStatus, QueueStatus.SENDING)).update();
        // 更新基站下发次数
        stationService.lambdaUpdate().setSql("send_times = IFNULL(send_times,0) + 1").eq(EptStation::getStationNum, jo.getString("stationNum")).update();
    }
}