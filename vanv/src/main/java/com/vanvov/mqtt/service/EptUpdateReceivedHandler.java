package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.modules.sendqueue.bo.StationReceived;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.quartz.task.SendQueueTask;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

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

    private final SendQueueTask task;

    private final EptStationMapper stationMapper;

    @Override
    public void process(JSONObject jo) {

        StationReceived info = JSONUtil.toBean(jo, StationReceived.class);
        EptSendQueue queue = sendQueueService.getById(info.getQueueId());

        if (queue != null) {

            queue.setStationNum(info.getStationNum());
            // 正在更新中
            queue.setStatus(QueueStatus.UPDATING.getVal());
            queue.setSendTime(new Date());
            sendQueueService.updateById(queue);

            // 更新基站下发次数
            stationMapper.updateTimesAdd(info.getStationNum());

            task.send(0, 1);
        }
    }
}
