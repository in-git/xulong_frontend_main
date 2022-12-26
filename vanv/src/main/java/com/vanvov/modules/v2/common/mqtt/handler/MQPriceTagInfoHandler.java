package com.vanvov.modules.v2.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.v2.common.mqtt.domain.MQPriceTagInfo;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 基站连接后按间隔 10s 周期上报
 * @author: Mao
 * @create: 2021-10-11 13:47
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("priceTagInfo")
public class MQPriceTagInfoHandler implements MqttMessageHandler {

    private final IEptSendQueueService queueService;

    private final IEptGoodsService goodsService;

    private final IEptPriceTagService priceTagService;

    @Override
    public void process(JSONObject jo) {
        MQPriceTagInfo object = jo.toJavaObject(MQPriceTagInfo.class);
        String count = object.getRangeTag();
        if (StringUtils.isBlank(count)) {
            log.debug("0个价签数据上报 {}", object.getStationNum());
            return;
        }
        if (StringUtils.isBlank(object.getStationNum())) {
            log.warn("缺少基站的编码：{}", object);
            return;
        }
        // 查询出与此基站相关且正在更新中的价签下发队列
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).eq(EptSendQueue::getStationNum, object.getStationNum()).list();
        if (queues != null && queues.size() > 0) {
            Map<String, MQPriceTagInfo.TagInfo> mTags = object.getTags().stream().collect(Collectors.toMap(MQPriceTagInfo.TagInfo::getTagCode, t -> t, (v1, v2) -> v1));
            // 处理价签下发结果
            queues.stream().filter(queue -> {
                //不在更新中的价签中
                if (!mTags.containsKey(queue.getTagCode())) return false;
                // 发送前的SN标识码
                int integer = mTags.get(queue.getTagCode()).getPacketSn();
                // 没有 [+1] 表示没更新
                return integer == (queue.getPacketSn() + 1);
            }).forEach(queue -> {
                queue.setStatus(QueueStatus.UPDATED.getValue());
                // 设置完成时间
                queue.setDoneTime(new Date());
                queueService.updateById(queue);
                // 更新商品刷新次数
                goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
            });
        }

        // 处理其他信号
        object.getTags().forEach(t -> {

            EptPriceTag tmp = priceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, t.getTagCode()).oneOpt().orElse(null);

            if (tmp == null) return;

            final long id = tmp.getTagId();

            priceTagService.lambdaUpdate().set(EptPriceTag::getLastOnlineTime, new Date()).set(EptPriceTag::getStatus, OnlineStatus.ON_LINE.getValue()).eq(EptPriceTag::getTagId, id).update();

            // 电量+温度+功率+速率
            if ("1".equals(t.getFlag())) {
                // 温度
                Optional.ofNullable(t.getCentigrade()).ifPresent(centigrade -> priceTagService.lambdaUpdate().set(EptPriceTag::getCentigrade, centigrade).eq(EptPriceTag::getTagId, id).update());
                // 电量
                Optional.ofNullable(t.getSoc()).ifPresent(soc -> priceTagService.lambdaUpdate().set(EptPriceTag::getSoc, soc).eq(EptPriceTag::getTagId, id).update());
                // todo 功率、速率
                return;
            }
            // 固件版本
            if ("2".equals(t.getFlag())) {
                Optional.ofNullable(t.getFwCode()).ifPresent(fw -> priceTagService.lambdaUpdate().set(EptPriceTag::getCurrentFwcode, fw).eq(EptPriceTag::getTagId, id).update());
                return;
            }
            // 屏参数（尺寸+IC+颜色+温度）
            if ("3".equals(t.getFlag())) {
                log.debug("屏参数: {}", jo);
                return;
            }
            // 硬件参数（IC+NFC+灯颜色）
            if ("4".equals(t.getFlag())) {
                log.debug("硬件参数: {}", jo);
            }
        });
    }
}
