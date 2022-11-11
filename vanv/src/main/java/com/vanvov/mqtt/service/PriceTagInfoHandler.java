package com.vanvov.mqtt.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.bo.PriceTag;
import com.vanvov.modules.priceTag.bo.PriceTagInfo;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.quartz.task.SendQueueTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 处理上报的价签信息
 * @author: Mao
 * @create: 2021-10-11 13:47
 */
@Service("priceTagInfo")
public class PriceTagInfoHandler implements MqttMessageHandler{

    @Autowired
    private IEptStationService stationService;

    @Autowired
    private EptPriceTagMapper priceTagMapper;

    @Autowired
    private IEptSendQueueService iEptSendQueueService;

    @Autowired
    private SendQueueTask task;

    @Autowired
    private EptStationMapper stationMapper;

    @Autowired
    private EptGoodsMapper goodsMapper;

    @Override
    public void process(JSONObject jo) {
        PriceTagInfo info = JSONUtil.toBean(jo, PriceTagInfo.class);

        // 更新基站价签数量
        stationService.lambdaUpdate().set(EptStation::getRangeTag, info.getRangeTag())
                .eq(EptStation::getStationNum, info.getStationNum()).update();

        // 更新价签状态
        List<PriceTag> tags = info.getTags();
        if (tags != null && tags.size() > 0) {
            List<PriceTag> collect = tags.stream().filter(x -> !"0".equals(x.getRssi())).collect(Collectors.toList());
            priceTagMapper.updateTagStatus(collect);
        }

        // 更新下发队列状态（By zsj on Nov 11, 2022 Fri 9:49） ...

        if (CollUtil.isNotEmpty(tags)) {
            for (PriceTag tagLocal : tags) {
                if (tagLocal.getPacketSn() != null) {
                    // tagCode须作截断匹配处理...

                    // 报错：**.BuilderException: Error evaluating expression 'ew.sqlSegment != null and ew.sqlSegment != '' and ew.nonEmptyOfWhere' ... Didn't start with 'is', 'get' or 'set'.
                    //SFunction<EptSendQueue, String> sFunction = new SFunction<EptSendQueue, String>() {
                    //    private static final long serialVersionUID = -7239843351974194033L;

                    //    @Override
                    //    public String apply(EptSendQueue queue) {
                    //        return CharSequenceUtil.subSufByLength(queue.getTagCode(), Math.min(queue.getTagCode().length(), 10));
                    //    }
                    //};
                    //SFunction<EptSendQueue, String> sFunction = (SFunction<EptSendQueue, String>) queue -> CharSequenceUtil.subSufByLength(queue.getTagCode(), Math.min(queue.getTagCode().length(), 10));

                    //EptSendQueue oneSendQueue = iEptSendQueueService.lambdaQuery()
                    //        .eq(sFunction, tagLocal.getTagCode())
                    //        .eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal())
                    //        .eq(EptSendQueue::getPacketSn, tagLocal.getPacketSn() - 1)
                    //        .one();
                    QueryWrapper<EptSendQueue> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("status", QueueStatus.UPDATING.getVal()).eq("packet_sn", tagLocal.getPacketSn() - 1).apply("substring(tag_code, GREATEST(-1 * char_length(tag_code), -10)) = {0}", tagLocal.getTagCode());
                    EptSendQueue oneSendQueue = iEptSendQueueService.getOne(queryWrapper);

                    if (oneSendQueue != null) {
                        oneSendQueue.setStatus(QueueStatus.UPDATED.getVal());
                        oneSendQueue.setDoneTime(new Date());
                        iEptSendQueueService.updateById(oneSendQueue);

                        // 更新商品刷新次数
                        goodsMapper.updateTimesAdd(oneSendQueue.getGoodsId());
                        // 更新价签最近更新时间
                        priceTagMapper.updateTimesAdd(oneSendQueue.getTagCode());
                    }
                }
            }
        }

        task.send(0, 1);
    }
}
