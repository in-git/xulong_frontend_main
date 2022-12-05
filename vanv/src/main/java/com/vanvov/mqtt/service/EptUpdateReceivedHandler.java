package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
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

    private final EptGoodsMapper goodsMapper;

    private final EptPriceTagMapper priceTagMapper;

    @Override
    public void process(JSONObject jo) {
        StationReceived info = JSONUtil.toBean(jo, StationReceived.class);
        EptSendQueue queue = sendQueueService.getById(info.getQueueId());
        System.out.println(("接收 = " + queue));
        if (queue != null) {
            queue.setStationNum(info.getStationNum());
            queue.setStatus(QueueStatus.UPDATED.getVal());
            queue.setDoneTime(new Date());
            sendQueueService.updateById(queue);

            // 更新基站下发次数
            stationMapper.updateTimesAdd(info.getStationNum());
            //更新商品刷新次数
            goodsMapper.updateTimesAdd(queue.getGoodsId());
            //更新价签最近更新时间
            priceTagMapper.updateTimesAdd(queue.getTagCode());

            task.send(0, 1);
        }
    }
}
