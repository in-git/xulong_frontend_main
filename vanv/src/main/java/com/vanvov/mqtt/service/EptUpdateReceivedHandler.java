package com.vanvov.mqtt.service;

import cn.hutool.core.util.ObjectUtil;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @description: 对基站收到下发数据后立即发出的应答数据包进行处理
 * @author: zsj
 * @create: 2022-11-09 16:16/2022-11-10 17:28
 */
@Service("eptUpdateReceived")
public class EptUpdateReceivedHandler implements MqttMessageHandler {

    @Autowired
    private IEptSendQueueService sendQueueService;

    @Autowired
    private SendQueueTask task;

    @Autowired
    private EptStationMapper stationMapper;

    @Autowired
    private EptGoodsMapper goodsMapper;

    @Autowired
    private EptPriceTagMapper priceTagMapper;

    @Override
    public void process(JSONObject jo) {
        StationReceived info = JSONUtil.toBean(jo, StationReceived.class);

        EptSendQueue one = sendQueueService.lambdaQuery().eq(EptSendQueue::getQueueId, info.getQueueId()).one();

        if (one != null) {
            String strPreviousPacketSN = one.getPacketSn();
            String strCurrentPacketSN = info.getPacketSN();

            if (ObjectUtil.isNull(strPreviousPacketSN)) {
                one.setPacketSn(strCurrentPacketSN);
            } else {
                int iPreviousPacketNumber = Integer.parseInt(strPreviousPacketSN);
                int iCurrentPacketNumber = Integer.parseInt(strCurrentPacketSN);

                if (iCurrentPacketNumber == iPreviousPacketNumber/* + 1*/) {
                    one.setStationNum(info.getStationNum());
                    one.setStatus(QueueStatus.UPDATED.getVal());
                    one.setDoneTime(new Date());
                    sendQueueService.updateById(one);
                    //更新基站下发次数
                    stationMapper.updateTimesAdd(info.getStationNum());
                    //更新商品刷新次数
                    goodsMapper.updateTimesAdd(one.getGoodsId());
                    //更新价签最近更新时间
                    priceTagMapper.updateTimesAdd(one.getTagCode());
                }
            }

            task.send(0, 1);
        }
    }
}
