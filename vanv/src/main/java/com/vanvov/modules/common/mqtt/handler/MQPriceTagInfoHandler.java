package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.common.mqtt.domain.MQPriceTagInfo;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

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

    private final IEptStationService stationService;

    private final RedisCacheService redisCacheService;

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
        // 查询基站
        EptStation station = stationService.lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum, EptStation::getDeptId).eq(EptStation::getStationNum, object.getStationNum()).one();
        if (station == null) {
            return;
        }
        Long id = station.getStationId();
        // 更新基站信号范围内价签个数与基站的状态
        long range = object.getTags().stream().map(MQPriceTagInfo.TagInfo::getTagCode).distinct().count();
        stationService.lambdaUpdate().set(EptStation::getRangeTag, range).set(EptStation::getStatus, OnlineStatus.ON_LINE).eq(EptStation::getStationId, id).update();
        // 处理数据
        handler(station, object.getTags());
    }

    /**
     * @param station 基站
     * @param tags    价签信息
     */
    private void handler(EptStation station, List<MQPriceTagInfo.TagInfo> tags) {
        // 基站编号
        String stationNum = station.getStationNum();
        // 商家ID
        Long deptId = station.getDeptId();
        // 基站ID
        Long stationId = station.getStationId();
        // 更新中数量
        long tCount = queueService.lambdaQuery().select(EptSendQueue::getQueueId).eq(EptSendQueue::getStationNum, stationNum).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.SENDING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATING).or(qwr -> qwr.in(EptSendQueue::getStatus, QueueStatus.OVERDUE, QueueStatus.DELETED).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusMinutes(30)))).count();
        // 遍历价签
        tags.forEach(t -> {
            String str = RedisKey.TAG_QUEUE + t.getTagCode() + "_" + (t.getPacketSn() - 1);
            // 队列状态更新
            if (tCount > 0) {
                // 查询价签code
                String queueId = redisCacheService.getObjectCache(str);
                if (queueId != null) {

                    EptSendQueue queue = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getGoodsId).eq(EptSendQueue::getQueueId, queueId).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.SENDING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATING).or(qwr -> qwr.in(EptSendQueue::getStatus, QueueStatus.OVERDUE, QueueStatus.DELETED).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusMinutes(30)))).one();
                    if (queue != null) {

                        String tagCode = redisCacheService.getObjectCache(RedisKey.QUEUE_TAG + queueId);
                        // 设置为已更新
                        if (queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED).set(EptSendQueue::getDoneTime, LocalDateTime.now()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update()) {
                            // 主动移除redis缓存
                            redisCacheService.deleteObject(RedisKey.QUEUE_CACHE + queue.getQueueId());
                            // 商品刷新次数
                            goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
                            // 价签刷新次数
                            priceTagService.lambdaUpdate().set(EptPriceTag::getLastUpdateTime, new Date()).setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptPriceTag::getTagCode, tagCode).eq(EptPriceTag::getDeptId, deptId).update();
                        }
                    }
                }
            }
            // 价签状态变更
            List<EptPriceTag> tagList = priceTagService.lambdaQuery().select(EptPriceTag::getStationId, EptPriceTag::getTagId, EptPriceTag::getRssi, EptPriceTag::getBindMode).eq(EptPriceTag::getDeptId, deptId).apply("tag_code REGEXP '^(([0-9]{6})|([0-9]{8})){0,1}" + t.getTagCode() + "$'").list();

            if (tagList != null && tagList.size() > 0) {
                for (EptPriceTag tag : tagList) {
                    Long id = tag.getTagId();
                    // 更换信号强度更高的基站
                    boolean auto = "0".equals(tag.getBindMode()) && (tag.getRssi() < t.getRssi()) && (!stationId.equals(tag.getStationId()));
                    if (auto) {
                        String sNum = stationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, tag.getStationId()).oneOpt().map(EptStation::getStationNum).orElse("未知");
                        log.info("{} 基站变更 {}:{} --> {}:{}", t.getTagCode(), sNum, tag.getRssi(), stationNum, t.getRssi());
                    }
                    // 修改状态
                    boolean modify = auto || Objects.equals(stationId, tag.getStationId());
                    LambdaUpdateChainWrapper<EptPriceTag> wrapper = priceTagService.lambdaUpdate().set(auto, EptPriceTag::getStationId, stationId).set(modify, EptPriceTag::getRssi, t.getRssi()).set(modify, EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(modify, EptPriceTag::getLastOnlineTime, LocalDateTime.now()).set(EptPriceTag::getNLast, 0).eq(EptPriceTag::getTagId, id);
                    // 电量+温度+功率+速率
                    if (((byte) 1) == t.getFlag()) {
                        // 温度
                        wrapper.set(EptPriceTag::getCentigrade, t.getValue1());
                        // 电量
                        short soc;
                        if (0xff == t.getValue0()) {
                            soc = (short) (((t.getValue2() & 0xff) << 8) | t.getValue3());
                        } else {
                            soc = t.getValue0();
                            // 速率功率
                            wrapper.set(EptPriceTag::getPower, t.getValue2()).set(EptPriceTag::getRate, t.getValue3());
                        }
                        wrapper.set(EptPriceTag::getSoc, soc);
                    } else if (((byte) 2) == t.getFlag()) {// 固件版本
                        if (t.getValue0() > 0) {
                            return;
                        }
                        String fwVersion = String.format("%d.%d.%d", t.getValue1(), t.getValue2(), t.getValue3());
                        wrapper.set(EptPriceTag::getFwVersion, fwVersion);
                    } else if (((byte) 3) == t.getFlag()) {// 屏参数（尺寸+IC+颜色+温度）
                        log.debug("屏参数: {}", tags);
                    } else if (((byte) 4) == t.getFlag()) {// 硬件参数（IC+NFC+灯颜色）
                        log.debug("硬件参数: {}", tags);
                    }
                    wrapper.update();
                }
            }
            // 属于统计数据
            if (redisCacheService.setHashKey(RedisKey.TAG_SET, t.getTagCode()) && redisCacheService.hashObject(str)) {
                redisCacheService.deleteObject(str);
                redisCacheService.increment(RedisKey.TAG_COUNT_RECEIVE + t.getTagCode(), 1, 1);
            }
        });
    }
}