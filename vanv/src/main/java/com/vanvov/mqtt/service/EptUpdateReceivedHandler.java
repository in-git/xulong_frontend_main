package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.mapper.EptStationMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: 下发处理成功
 * @author: Mao
 * @create: 2021-10-12 14:22
 * @remark
 */
@Slf4j
@AllArgsConstructor
@Service("eptUpdateReceived")
public class EptUpdateReceivedHandler implements MqttMessageHandler {

    private final IEptSendQueueService sendQueueService;

    private final EptStationMapper stationMapper;

    //private final SendQueueTask task;

    @Override
    public void process(JSONObject jo) {
        // 基站已接收主题
        EptSendQueue queue = sendQueueService.getById(jo.getLong("queueId"));
        if (queue == null) return;
        // 更新基站下发次数
        stationMapper.updateTimesAdd(jo.getStr("stationNum"));
        // 移除调用定时扫描，减少数据负担
        //task.send(0, 1);
    }
}
