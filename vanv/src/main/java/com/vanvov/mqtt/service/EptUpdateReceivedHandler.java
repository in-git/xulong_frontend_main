package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.modules.sendqueue.bo.StationReceived;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.quartz.task.SendQueueTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 对基站收到下发数据后立即发出的应答数据包进行处理
 * @author: zsj
 * @create: 2022-11-09 16:16/2022-11-10 17:28/2022-11-11 11:22
 */
@Service("eptUpdateReceived")
public class EptUpdateReceivedHandler implements MqttMessageHandler {

    @Autowired
    private IEptSendQueueService sendQueueService;

    @Autowired
    private SendQueueTask task;

    @Autowired
    private EptStationMapper stationMapper;

    @Override
    public void process(JSONObject jo) {
        StationReceived info = JSONUtil.toBean(jo, StationReceived.class);

        EptSendQueue oneSendQueue = sendQueueService.getById(info.getQueueId());

        if (oneSendQueue != null) {
            oneSendQueue.setStationNum(info.getStationNum());
            sendQueueService.updateById(oneSendQueue);

            // 更新基站下发次数
            stationMapper.updateTimesAdd(info.getStationNum());

            task.send(0, 1);
        }
    }
}
