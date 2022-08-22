package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.sendqueue.bo.PriceTagUpdated;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.quartz.task.SendQueueTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @description: 下发处理成功
 * @author: Mao
 * @create: 2021-10-12 14:22
 */
@Service("priceTagUpdated")
public class PriceTagUpdatedHandler implements MqttMessageHandler{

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
        PriceTagUpdated info = JSONUtil.toBean(jo, PriceTagUpdated.class);
        EptSendQueue one = sendQueueService.lambdaQuery().eq(EptSendQueue::getQueueId, info.getQueueId()).one();
        if (one != null) {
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

            task.send(0, 1);
        }
    }
}
