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
import java.util.Locale;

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

    /**
     * 根据基站ID与价签code的正则表达式查询
     *
     * @param id      基站ID
     * @param tagCode 价签编码
     */
    private static String conditionSQL(Long id, String tagCode) {
        return String.format(Locale.CHINA, "station_id = %d AND tag_code REGEXP '^([0-9]{8}){0,1}%s$'", id, tagCode);
    }

    /**
     * 根据基站编码与价签code的正则表达式查询
     *
     * @param num     基站编号
     * @param tagCode 价签编码
     */
    private static String conditionSQL(String num, String tagCode) {
        return String.format(Locale.CHINA, "station_num = %s AND tag_code REGEXP '^([0-9]{8}){0,1}%s$'", num, tagCode);
    }

    /**
     * 更新下发队列的状态
     *
     * @param num    基站ID
     * @param object 价签信息
     */
    private void sendQueueChange(Long num, MQPriceTagInfo object) {
        // 查询出与此基站相关且正在更新中的价签下发队列
        final String stationNum = object.getStationNum();
        int count = queueService.lambdaQuery().select(EptSendQueue::getQueueId).eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).eq(EptSendQueue::getStationNum, stationNum).count();
        // 没用待更新中的队列信息
        if (count == 0) return;
        object.getTags().forEach(t -> {
            // 查询队列中相关的内容
            queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getPacketSn, EptSendQueue::getGoodsId).eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).eq(EptSendQueue::getPacketSn, t.getPacketSn() - 1).apply(conditionSQL(stationNum, t.getTagCode())).oneOpt().ifPresent(queue -> {
                // 主动移除redis缓存
                redisCacheService.deleteObject(RedisKey.QUEUE_CACHE + queue.getQueueId());
                // 设置为已更新
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED.getValue()).set(EptSendQueue::getDoneTime, LocalDateTime.now()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
                // 商品刷新次数
                goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
                // 价签刷新次数
                priceTagService.lambdaUpdate().set(EptPriceTag::getLastUpdateTime, new Date()).setSql("refresh_times = IFNULL(refresh_times,0) + 1").apply(conditionSQL(num, t.getTagCode())).update();
                redisCacheService.increment(RedisKey.TAG_FLUSHED + t.getTagCode());
                int sum = redisCacheService.getObjectCache(RedisKey.TAG_COUNT + t.getTagCode());
                int recv = redisCacheService.getObjectCache(RedisKey.TAG_FLUSHING + t.getTagCode());
                int end = redisCacheService.getObjectCache(RedisKey.TAG_FLUSHED + t.getTagCode());
                log.info("{} send:{} recv:{} suc:{}", t.getTagCode(), sum, recv, end);
            });
        });
    }

    /**
     * 更新价签状态
     *
     * @param num  基站ID
     * @param tags 价签
     */
    private void changeTagState(final Long num, List<MQPriceTagInfo.TagInfo> tags) {
        tags.forEach(t -> {
            // 查询对应价签
            priceTagService.lambdaQuery().select(EptPriceTag::getTagId).apply(conditionSQL(num, t.getTagCode())).oneOpt().ifPresent(tag -> {
                Long id = tag.getTagId();
                // 更新价签在线状态
                LambdaUpdateChainWrapper<EptPriceTag> wrapper = priceTagService.lambdaUpdate().set(EptPriceTag::getRssi, t.getRssi()).set(EptPriceTag::getStatus, OnlineStatus.ON_LINE.getValue()).set(EptPriceTag::getLastOnlineTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, id);
                // 电量+温度+功率+速率
                if ("1".equals(t.getFlag())) {
                    // 电量
                    Integer soc = t.getValue0();
                    // 温度
                    Integer centigrade = t.getValue1();
                    // 功率
                    Float power = t.getValue2();
                    // 速率
                    Float rate = t.getValue3();
                    wrapper.set(soc != null, EptPriceTag::getSoc, soc).set(centigrade != null, EptPriceTag::getCentigrade, centigrade).set(power != null, EptPriceTag::getPower, power).set(rate != null, EptPriceTag::getRate, rate).update();
                    return;
                }
                // 固件版本
                if ("2".equals(t.getFlag())) {
                    log.debug("固件参数: {}", tags);
                    return;
                }
                // 屏参数（尺寸+IC+颜色+温度）
                if ("3".equals(t.getFlag())) {
                    log.debug("屏参数: {}", tags);
                    return;
                }
                // 硬件参数（IC+NFC+灯颜色）
                if ("4".equals(t.getFlag())) {
                    log.debug("硬件参数: {}", tags);
                }
            });
            // 统计价签刷新次数
            if (redisCacheService.hasObjectKey(RedisKey.TAG_FUNC_SN + t.getTagCode() + (t.getPacketSn() - 1))) {
                redisCacheService.increment(RedisKey.TAG_FLUSHED + t.getTagCode());
                int count = redisCacheService.getObjectCache(RedisKey.TAG_COUNT + t.getTagCode());
                int recv = redisCacheService.getObjectCache(RedisKey.TAG_FLUSHING + t.getTagCode());
                int end = redisCacheService.getObjectCache(RedisKey.TAG_FLUSHED + t.getTagCode());
                log.info("{} send:{} recv:{} suc:{}", t.getTagCode(), count, recv, end);
            }
        });
    }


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
        Long id = stationService.lambdaQuery().select(EptStation::getStationId).eq(EptStation::getStationNum, object.getStationNum()).oneOpt().map(EptStation::getStationId).orElse(null);
        if (id == null) {
            log.warn("未知的基站：{}", object);
            return;
        }
        // 更新基站信号范围内价签个数
        stationService.lambdaUpdate().set(EptStation::getRangeTag, object.getRangeTag()).eq(EptStation::getStationId, id).update();
        // 更新下发队列状态
        sendQueueChange(id, object);
        // 处理其他信号
        changeTagState(id, object.getTags());
    }
}