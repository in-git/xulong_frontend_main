package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.bo.PriceTag;
import com.vanvov.modules.priceTag.bo.PriceTagInfo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.enums.UpgradeResult;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.v2.send.SendService;
import com.vanvov.quartz.task.SendQueueTask;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 处理上报的价签信息
 * @author: Mao
 * @create: 2021-10-11 13:47
 */
@AllArgsConstructor
@Service("priceTagInfo")
public class PriceTagInfoHandler implements MqttMessageHandler {

    private final IEptStationService stationService;

    private final EptPriceTagMapper priceTagMapper;

    private final SendQueueTask task;

    private final IEptPriceTagService iEptPriceTagService;

    private final IEptSendQueueService queueService;


    private final EptGoodsMapper goodsMapper;

    @Override
    public void process(JSONObject jo) {

        PriceTagInfo info = JSONUtil.toBean(jo, PriceTagInfo.class);

        String strStationNum = info.getStationNum(); //反馈的基站编号（By zsj On Nov 16，2022 Wed 11:35）

        // 更新上报的每个价签对应的下发队列的状态，及其自身的在线状态（By zsj on Nov 11/15, 2022 Fri/Tue 9:49/14:56）......

        List<PriceTag> tags = info.getTags();

        if (tags != null && tags.size() > 0) {

            String tagCode; //后端收到的价签上报信息中的价签编码

            for (PriceTag tag : tags) { //现在设备端（基站+价签）提供了包流号Field，故无须判断tagLocal.getPacketSn()是否为空

                tagCode = tag.getTagCode();
                QueryWrapper<EptSendQueue> wrapper = new QueryWrapper<>();
                wrapper.eq("status", QueueStatus.UPDATING.getVal())
                        .eq("packet_sn", tag.getPacketSn() - 1)
                        .eq("tag_code", SpringUtils.getBean(SendService.class).tagCodeSub(tag.getTagCode()));

                EptSendQueue queue = queueService.getOne(wrapper);

                if (queue != null) {
                    queue.setStatus(QueueStatus.UPDATED.getVal());
                    queue.setDoneTime(new Date());
                    queueService.updateById(queue);


                    //更新商品刷新次数
                    goodsMapper.updateTimesAdd(queue.getGoodsId());
                    //更新价签最近更新时间
                    priceTagMapper.updateTimesAdd(queue.getTagCode());
                }

                if (tag.getFlag() != null) { //当硬件侧提供此信息后，可免去判断

                    EptPriceTag eptUpgrade = iEptPriceTagService.lambdaQuery()
                            .apply(tagCode)
                            .one();

                    switch (tag.getFlag()) {
                        case 1: //信息类型：电量+温度+功率+速率
                            //...
                            break;
                        case 2: //信息类型：固件版本
                            String strCurrentFwcode = eptUpgrade.getCurrentFwcode();
                            String strRequestedFwcode = eptUpgrade.getRequestedFwcode();
                            String feedbackFwCode = tag.getFwCode();

                            if (strCurrentFwcode == null || !strCurrentFwcode.equalsIgnoreCase(feedbackFwCode)) {
                                eptUpgrade.setCurrentFwcode(feedbackFwCode);
                            }

                            if (strRequestedFwcode == null) {
                                eptUpgrade.setRequestedFwcode(feedbackFwCode);
                            } else if (strRequestedFwcode.equalsIgnoreCase(feedbackFwCode)) {
                                eptUpgrade.setUpgradeResult(UpgradeResult.SUCCEED.getVal());
                            } else {
                                eptUpgrade.setUpgradeResult(UpgradeResult.FAILED.getVal());
                            }

                            iEptPriceTagService.updateById(eptUpgrade);

                            break;
                        case 3: //信息类型：屏参数（尺寸+IC+颜色+温度）
                            //...
                            break;
                        case 4: //信息类型：硬件参数（IC+NFC+灯颜色）
                            //...
                            break;
                        default:
                    }
                }

                // 更新价签在线（与否的）状态
                List<PriceTag> collect = tags.stream().filter(x -> !"0".equals(x.getRssi())).collect(Collectors.toList());
                priceTagMapper.updateTagStatus(collect);
            }
        }

        // 更新基站价签数量
        stationService.lambdaUpdate().set(EptStation::getRangeTag, info.getRangeTag())
                .eq(EptStation::getStationNum, strStationNum).update();

        task.send(0, 1);
    }
}
