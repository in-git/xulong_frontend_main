package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.DateTimeUtils;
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
import java.util.concurrent.TimeUnit;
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
        // 标记基站在线
        redisCacheService.setObjectCache(RedisKey.GROUP_STATION_STATE + object.getStationNum(), OnlineStatus.ON_LINE.getValue(), 30, TimeUnit.MINUTES);
        // 新协议转换
        List<JSONObject> tags = jo.getObject("tags", new TypeReference<>() {
        });
        List<MQPriceTagInfo.TagInfo> objects = tags.stream().peek(t -> {
            if (t.containsKey("stateWordSum") && t.containsKey("word0")) {
                Integer word0 = t.getInteger("word0");
                byte i1 = (byte) ((word0 >> 16) & 0xff);
                byte i2 = (byte) ((word0 >> 8) & 0xff);
                byte i3 = (byte) (word0 & 0xff);
                // 版本
                String version = i1 + "." + i2 + "." + i3;
                t.put("version", version);
                Integer word1 = t.getInteger("word1");
                // 电压
                int soc = ((word1 >> 16) & 0xffff);
                t.put("soc", soc);
                // 温度
                int c = ((word1 >> 8) & 0xff);
                t.put("celsius", c);
                // 协议变更
                t.put("nProto", true);
            }
        }).map(t -> t.toJavaObject(MQPriceTagInfo.TagInfo.class)).collect(Collectors.toList());
        // 处理数据
        handler(station, objects);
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
        // 1小时以内未成功更新的记录
        long tCount = queueService.lambdaQuery().select(EptSendQueue::getQueueId).eq(EptSendQueue::getStationNum, stationNum).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.in(EptSendQueue::getStatus, QueueStatus.SENDING, QueueStatus.UPDATING, QueueStatus.TIMEOUT, QueueStatus.CANCEL).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusHours(1))).count();

        tags.forEach(t -> {
            // 有1小时以内未成功更新的记录
            if (tCount > 0 && !stationService.isNewProto(stationNum)) {
                String str = RedisKey.PRICE_TAG_CALL_QUEUE_ID + t.getTagCode() + "_" + (t.getPacketSn() - 1);
                // 查找关联的QUEUE：tagCode_SN => queueId
                String queueId = redisCacheService.getObjectCache(str);

                if (queueId != null) {
                    EptSendQueue queue = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getGoodsId).eq(EptSendQueue::getQueueId, queueId).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.in(EptSendQueue::getStatus, QueueStatus.SENDING, QueueStatus.UPDATING, QueueStatus.TIMEOUT, QueueStatus.CANCEL).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusHours(1))).one();

                    if (queue != null) {
                        // 设置为已更新
                        if (queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update()) {
                            // 主动移除redis缓存
                            redisCacheService.deleteObject(RedisKey.JSON_REF_PRICE_TAG_SEND_QUEUE + queue.getQueueId());
                            // 商品刷新次数
                            goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
                            // 价签刷新次数
                            priceTagService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").set(EptPriceTag::getLastUpdateTime, new Date()).eq(EptPriceTag::getTagCode, queue.getTagCode()).eq(EptPriceTag::getDeptId, deptId).update();
                        }
                    }
                    // 移除缓存
                    redisCacheService.deleteObject(str);
                }
            }
            // 与tagCode匹配的价签
            List<EptPriceTag> priceTags = priceTagService.lambdaQuery().select(EptPriceTag::getStationId, EptPriceTag::getTagId, EptPriceTag::getRssi, EptPriceTag::getBindMode).eq(EptPriceTag::getDeptId, deptId).apply("tag_code REGEXP '^(([0-9]{6})|([0-9]{8})){0,1}" + t.getTagCode() + "$'").list();

            if (priceTags != null && !priceTags.isEmpty()) {
                t.setRssi(t.getRssi() < 0 ? 0 : (t.getRssi() > 254 ? 254 : t.getRssi()));
                for (EptPriceTag tag : priceTags) {
                    Long id = tag.getTagId();
                    // 记录信号值,过期时间为15分钟
                    redisCacheService.setObjectCache(RedisKey.EACH_SIGNAL_FROM_STATION + t.getTagCode() + ":" + stationNum, t.getRssi(), 15, TimeUnit.MINUTES);

                    LambdaUpdateChainWrapper<EptPriceTag> wrapper = priceTagService.lambdaUpdate();
                    wrapper.eq(EptPriceTag::getTagId, id);

                    boolean auto = false;
                    // 无任务执行&自动绑定模式&不是同一个基站
                    String prefix = RedisKey.PRICE_TAG_CALL_QUEUE_ID + t.getTagCode() + "_*";
                    if (!redisCacheService.hasValues(prefix) && "0".equals(tag.getBindMode()) && !Objects.equals(stationId, tag.getStationId())) {
                        // 不是同一个基站且信号值更强时自动切换基站
                        if (t.getRssi() > (tag.getRssi() + 10)) {
                            // 距离上次更新超过30分钟强制切换
                            LocalDateTime lastOnline = DateTimeUtils.dateToDateTime(tag.getLastOnlineTime()).plusMinutes(30);
                            if (lastOnline.isAfter(LocalDateTime.now())) {
                                auto = true;
                            }
                            // 原基站下未完成的任务数量为0则可以切换
                            else if (queueService.lambdaQuery().select(EptSendQueue::getQueueId).eq(EptSendQueue::getTagCode, tag.getTagCode()).eq(EptSendQueue::getStationNum, stationNum).and(wr -> wr.in(EptSendQueue::getStatus, QueueStatus.SENDING, QueueStatus.UPDATING).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusHours(1))).count() == 0) {
                                auto = true;
                            }
                        }
                    }

                    if (auto) {
                        wrapper.set(EptPriceTag::getStationId, stationId);
                        log.info("{} 自动切换基站 {} rssi:{} -> {}", t.getTagCode(), stationNum, tag.getRssi(), (byte) t.getRssi());
                    }

                    int params = 0;
                    // 同一个基站或切换基站
                    if (Objects.equals(stationId, tag.getStationId()) || auto) {
                        params += 1;
                        wrapper.set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getRssi, (byte) t.getRssi()).set(EptPriceTag::getLastOnlineTime, new Date());
                    }
                    if (t.isNProto()) {
                        wrapper
                                // 温度
                                .set(EptPriceTag::getCentigrade, t.getCelsius() > 0x80 ? 0 : t.getCelsius())
                                // 电压
                                .set(EptPriceTag::getSoc, t.getSoc())
                                // 版本
                                .set(EptPriceTag::getFwVersion, t.getVersion());
                    } else {
                        // 电量+温度+功率+速率
                        if (((byte) 1) == t.getFlag()) {
                            // 温度
                            wrapper.set(EptPriceTag::getCentigrade, t.getValue1() > 0x80 ? 0 : t.getValue1());
                            // 电量
                            short soc;
                            if (0xff == t.getValue0()) {
                                soc = (short) (((t.getValue2() & 0xff) << 8) | t.getValue3());
                            } else {
                                soc = t.getValue0();
                                // 速率功率
                                wrapper.set(EptPriceTag::getPower, t.getValue2()).set(EptPriceTag::getRate, t.getValue3());
                            }
                            params += 1;
                            wrapper.set(EptPriceTag::getSoc, soc);
                        } else if (((byte) 2) == t.getFlag() && t.getValue0() <= 0) {
                            params += 1;
                            // 固件版本
                            wrapper.set(EptPriceTag::getFwVersion, t.getValue1() + "." + t.getValue2() + "." + t.getValue3());
                        } else if (((byte) 3) == t.getFlag()) {// 屏参数（尺寸+IC+颜色+温度）
                            log.debug("屏参数: {}", tags);
                        } else if (((byte) 4) == t.getFlag()) {// 硬件参数（IC+NFC+灯颜色）
                            log.debug("硬件参数: {}", tags);
                        }
                    }

                    if (t.isNProto() || params > 0) {
                        wrapper.update();
                    }
                }
            }
        });
    }
}