package com.vanvov.modules.v2.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.v2.common.mqtt.domain.MQPriceTagInfo;
import com.vanvov.modules.v2.common.utils.StrUtils;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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

    private final RedisCache redisCache;

    /**
     * @param tagCode 价签编码
     * @return 包含mysql 内置函数的 SQL语句
     */
    private static String tagSQL(String tagCode) {
        return " WHERE (IF(LENGTH(tag_code)>10,SUBSTRING(tag_code,9),tag_code) = '" + tagCode + "')";
    }


    /**
     * 更新下发队列的状态
     *
     * @param object 价签信息
     */
    private void sendQueueChange(MQPriceTagInfo object) {
        // 查询出与此基站相关且正在更新中的价签下发队列
        List<EptSendQueue> queues = queueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).eq(EptSendQueue::getStationNum, object.getStationNum()).list();
        // 没用待更新中的队列信息
        if (queues == null || queues.size() == 0) return;

        Map<String, MQPriceTagInfo.TagInfo> mTags = object.getTags().stream().collect(Collectors.toMap(MQPriceTagInfo.TagInfo::getTagCode, t -> t, (v1, v2) -> v1));
        // 过滤出更新成功的价签
        List<EptSendQueue> list = queues.stream().filter(queue -> {
            String str = StrUtils.subAfterStr(queue.getTagCode(), 10);
            //不在更新中的价签中
            if (!mTags.containsKey(str)) return false;
            // 发送前的SN标识码
            int integer = mTags.get(str).getPacketSn();
            // 没有 [+1] 表示没更新
            return integer == (queue.getPacketSn() + 1);
        }).peek(t -> {
            // 更新成功移除缓存
            redisCache.deleteObject(String.valueOf(t.getQueueId()));
            // 设置状态为已更新
            t.setStatus(QueueStatus.UPDATED.getValue());
            // 设置完成时间
            t.setDoneTime(new Date());
            // 更新商品刷新次数
            goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, t.getGoodsId()).update();
            // 更新价签刷新次数（使用msql内置函数判断tagCode的长度再截取做比较）
            priceTagService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").last(tagSQL(t.getTagCode())).update();
        }).collect(Collectors.toList());

        queueService.updateBatchById(list);
    }

    /**
     * 价签发送计数
     */
    private void tagCount(MQPriceTagInfo object) {
        String prefix = "test_" + object.getStationNum() + "_";
        RedisTemplate redisTemplate = redisCache.redisTemplate;
        for (MQPriceTagInfo.TagInfo t : object.getTags()) {
            if (redisTemplate.hasKey(prefix + t.getTagCode()) && 9528 == t.getPacketSn()) {
                int total = (int) redisTemplate.opsForValue().get(prefix + t.getTagCode());
                int count = (int) redisTemplate.opsForValue().get("test_count_" + t.getTagCode());
                if (count < total) {
                    redisTemplate.opsForValue().increment("test_count_" + t.getTagCode(), 1);
                    log.info("{} send:{} recv:{}", t.getTagCode(), total, count + 1);
                }
            }
        }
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
        // 价签计数
        tagCount(object);
        // 更新下发队列状态
        sendQueueChange(object);
        // 处理其他信号
        object.getTags().forEach(t -> {
            List<EptPriceTag> tmp = priceTagService.lambdaQuery().select(EptPriceTag::getTagId).last(tagSQL(t.getTagCode())).list();
            if (tmp == null || tmp.size() == 0) return;
            final long id = tmp.get(0).getTagId();
            // 更新价签在线状态
            priceTagService.lambdaUpdate().set(EptPriceTag::getRssi, t.getRssi()).set(EptPriceTag::getStatus, OnlineStatus.ON_LINE.getValue()).set(EptPriceTag::getLastOnlineTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, id).update();

            // 电量+温度+功率+速率
            if ("1".equals(t.getFlag())) {
                // 电量
                Optional.ofNullable(t.getValue0()).ifPresent(soc -> priceTagService.lambdaUpdate().set(EptPriceTag::getSoc, soc).eq(EptPriceTag::getTagId, id).update());
                // 温度
                Optional.ofNullable(t.getValue1()).ifPresent(centigrade -> priceTagService.lambdaUpdate().set(EptPriceTag::getCentigrade, centigrade).eq(EptPriceTag::getTagId, id).update());
                // 功率
                Optional.ofNullable(t.getValue2()).ifPresent(power -> priceTagService.lambdaUpdate().set(EptPriceTag::getPower, power).eq(EptPriceTag::getTagId, id).update());
                // 速率
                Optional.ofNullable(t.getValue3()).ifPresent(rate -> priceTagService.lambdaUpdate().set(EptPriceTag::getRate, rate).eq(EptPriceTag::getTagId, id).update());
                return;
            }
            // 固件版本
            if ("2".equals(t.getFlag())) {
                log.debug("固件参数: {}", jo);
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
