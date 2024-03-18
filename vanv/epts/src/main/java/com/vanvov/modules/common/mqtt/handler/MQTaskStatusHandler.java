package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.modules.common.domain.BelongStation;
import com.vanvov.modules.common.mqtt.domain.MQTaskStatus;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagRef;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.Set;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/18
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("taskStatusPop")
public class MQTaskStatusHandler implements MqttMessageHandler {
    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    private final IEptSendQueueService queueService;

    private final IEptGoodsService goodsService;

    private final IEptPriceTagService priceTagService;

    private final IEptStationService stationService;

    private final RedisCacheService redisCacheService;

    @Override
    public void process(JSONObject jo) {
        MQTaskStatus object = jo.toJavaObject(MQTaskStatus.class);
        // 查看基站是否存在
        EptStation station = stationService.lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum, EptStation::getDeptId).eq(EptStation::getStationNum, object.getStationNum()).one();
        if (station == null) {
            log.warn("NOT FOUND STATION ON DB. {}", jo);
            return;
        }
        boolean CANCEL = null == object.getTaskListNull() || ((byte) 0 != object.getTaskListNull());
        if (CANCEL) {
            // 名单状态
            String num = object.getStationNum();
            String RECV = RedisKey.GROUP_STATION_WHITE_RECV + num;
            String ENROLL = RedisKey.GROUP_STATION_WHITE_ENROLL + num;
            if (redisCacheService.hashObject(RECV)) {
                // 清除白名单
                redisCacheService.deleteObject(RECV);
                redisCacheService.deleteObject(ENROLL);
                logger.info("{} CANCEL ENROLL_WHITE_NAME. {}", num, object);

                // 推图任务
                String key1 = RedisKey.GROUP_SEND_QUEUE + num;
                // 固件更新
                String key2 = RedisKey.GROUP_SEND_UPGRADE + num;
                // 闪灯任务
                String key3 = RedisKey.GROUP_SEND_LIGHT + num;

                // 非在册名单任务转移
                String NO_ENROLL_QUEUE = RedisKey.GROUP_NOT_ENROLL_QUEUE + num;
                Long qCount = redisCacheService.countList(NO_ENROLL_QUEUE);
                if (qCount > 0) {
                    Object[] objects = redisCacheService.lPop(NO_ENROLL_QUEUE, qCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key1, objects);
                }
                String NOT_ENROLL_UPGRADE = RedisKey.GROUP_NOT_ENROLL_UPGRADE + num;
                Long uCount = redisCacheService.countList(NOT_ENROLL_UPGRADE);
                if (uCount > 0) {
                    Object[] objects = redisCacheService.lPop(NOT_ENROLL_UPGRADE, uCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key2, objects);
                }
                String NOT_ENROLL_LIGHT = RedisKey.GROUP_NOT_ENROLL_LIGHT + num;
                Long lCount = redisCacheService.countList(NOT_ENROLL_LIGHT);
                if (uCount > 0) {
                    Object[] objects = redisCacheService.lPop(NOT_ENROLL_LIGHT, lCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key3, objects);
                }

                // 剩余推图任务
                Long count1 = redisCacheService.countList(key1);
                // 剩余固件升级任务
                Long count2 = redisCacheService.countList(key2);
                // 剩余闪灯任务
                Long count3 = redisCacheService.countList(key3);
                log.info("RECV: {} => {} , {} => {} , {} => {}", key1, count1, key2, count2, key3, count3);
                // 还有任务则发送名单重推
                redisCacheService.publish(num, RedisKey.GROUP_TASK_RUN, count1 + count2 + count3);
                //
                Set<PriceTagRef> objects = redisCacheService.getSetAll(RedisKey.EACH_STATION_IN_PRICE_TAG_TOPIC + object.getStationNum());
                for (PriceTagRef ref : objects) {
                    // 临时名单
                    redisCacheService.addHashSet(RedisKey.GROUP_STATION_WHITE_IN_LIST + ref.getNum(), ref.getTagCode());
                    // 切换基站推送
                    PriceTagPacket packet = new PriceTagPacket(ref.getTagCode(), ref.getPacketSn());
                    packet.setQueueId(ref.getQueueId());
                    logger.warn("{} => {} DO_RE_PUSH_{} {}", object.getStationNum(), ref.getNum(), ref.getTagCode(), packet);
                    redisCacheService.publish(ref.getNum(), RedisKey.GROUP_SEND_QUEUE, packet);
                    // 移除下发的数据
                    redisCacheService.delHashSet(RedisKey.EACH_STATION_IN_PRICE_TAG_TOPIC + object.getStationNum(), ref);
                }
            }
        }

        Long deptId = station.getDeptId();
        // 更新基站状态
        stationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.ON_LINE).eq(EptStation::getStationNum, object.getStationNum()).update();
        // 图片下发
        if (object.getTaskFlag() == 0) {
            object.getTypeTaskAttr().forEach(t -> {
                // 查询队列ID
                String str = RedisKey.PRICE_TAG_CALL_QUEUE_ID + t.getTagCode() + "_" + t.getPacketSn();
                // 查找关联的QUEUE：tagCode_SN => queueId
                String queueId = redisCacheService.getObjectCache(str);
                if (queueId != null) {
                    EptSendQueue queue = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getGoodsId, EptSendQueue::getSendTime).eq(EptSendQueue::getQueueId, queueId).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.in(EptSendQueue::getStatus, QueueStatus.SENDING, QueueStatus.UPDATING, QueueStatus.TIMEOUT, QueueStatus.CANCEL).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusHours(1))).one();

                    if (queue != null) {
                        // 0x00:更新成功 0x80:新任务替换旧任务
                        if (t.getState() == 0 || t.getState() == 0x80) {
                            // 设置为已更新
                            if (queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update()) {
                                // 商品刷新次数
                                goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
                                // 价签刷新次数
                                priceTagService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getLastUpdateTime, new Date()).set(EptPriceTag::getLastOnlineTime, new Date()).eq(EptPriceTag::getTagCode, queue.getTagCode()).eq(EptPriceTag::getDeptId, deptId).update();
                            }
                        } else {
                            // 组网顺序
                            String belongs = RedisKey.GROUP_STATION_BELONG + object.getStationNum();
                            Set<BelongStation> belongStationSets = redisCacheService.getSetAll(belongs);

                            LocalDateTime sendTime = DateTimeUtils.dateToDateTime(queue.getSendTime());
                            // 首次下发距离此时30分钟以内
                            sendTime = sendTime.plusMinutes(30L);
                            // 点名失败、发送失败、更新超时,根据信号、基站编号切换基站
                            if (sendTime.isAfter(LocalDateTime.now())) {
                                // 已用过的基站
                                String EACH_IN = RedisKey.EACH_STATION_IN_PRICE_TAG + t.getTagCode() + ":";
                                // 根据上报的信号值计算基站排序
                                String EACH_SIGNAL = RedisKey.EACH_SIGNAL_FROM_STATION + t.getTagCode() + ":";
                                // 信号值
                                BelongStation belongStation = belongStationSets.stream()
                                        // 过滤出未下发过的基站
                                        .filter(t1 -> !redisCacheService.hashObject(EACH_IN + t1.getNum()))
                                        // 根据信号重新排序
                                        .peek(t1 -> {
                                            // 信号值
                                            Short rssi = redisCacheService.getObjectCache(EACH_SIGNAL + t1.getNum());
                                            if (rssi == null) {
                                                log.info("{} NOT FOUND rssi FROM {} {}", t.getTagCode(), EACH_SIGNAL, t1.getNum());
                                                return;
                                            }
                                            t1.setBelong((short) (t1.getBelong() - rssi));
                                        })
                                        // 获取第一个
                                        .min(Comparator.comparing(BelongStation::getBelong)).orElse(null);
                                log.info("{} STATE => {} {}_{} => {}", object.getStationNum(), t.getState(), t.getTagCode(), t.getPacketSn(), belongStation);
                                // 设置超时
                                if (belongStation == null) {
                                    queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.TIMEOUT).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
                                } else {
                                    // 立即重推
                                    if (t.getState() < 0x80 || CANCEL) {
                                        // 临时名单
                                        redisCacheService.addHashSet(RedisKey.GROUP_STATION_WHITE_IN_LIST + belongStation.getNum(), t.getTagCode());
                                        // 切换基站推送
                                        PriceTagPacket packet = new PriceTagPacket(t.getTagCode(), t.getPacketSn());
                                        packet.setQueueId(queueId);
                                        logger.warn("{} => {} CALL_RE_PUSH_{} {}", object.getStationNum(), belongStation.getNum(), t.getTagCode(), t);
                                        redisCacheService.publish(belongStation.getNum(), RedisKey.GROUP_SEND_QUEUE, packet);
                                    } else {
                                        PriceTagRef ref = new PriceTagRef(t.getTagCode(), t.getPacketSn(), belongStation.getNum());
                                        ref.setQueueId(queueId);
                                        redisCacheService.addHashSet(RedisKey.EACH_STATION_IN_PRICE_TAG_TOPIC + object.getStationNum(), ref);
                                        logger.warn("{} => {} WAIT_RE_PUSH_{} {}", object.getStationNum(), belongStation.getNum(), t.getTagCode(), t);
                                    }
                                }
                            } else {
                                //已超过半个小时,设置为超时
                                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.TIMEOUT).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
                            }
                        }
                    } else {
                        logger.info("{} NOT FOUND QUEUE. {}", t.getTagCode(), t);
                    }
                } else {
                    logger.info("{} QUEUE_ID NULL. {}", t.getTagCode(), t);
                }
                redisCacheService.deleteObject(str);
            });
            return;
        }

        // 固件升级
        if (object.getTaskFlag() == 1) {
            object.getTypeTaskAttr().forEach(t -> {
                if (t.getState() == 0) {
                    // 与tagCode匹配的价签
                    LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                    wrapper.select(EptPriceTag::getTagCode, EptPriceTag::getFwTarget).eq(EptPriceTag::getDeptId, deptId).apply("tag_code REGEXP '^(([0-9]{6})|([0-9]{8})){0,1}" + t.getTagCode() + "$'");
                    priceTagService.list(wrapper).stream().filter(t1 -> StringUtils.isNotBlank(t1.getFwTarget())).forEach(t1 -> {
                        LambdaUpdateWrapper<EptPriceTag> tWrapper = new LambdaUpdateWrapper<>();
                        tWrapper.set(EptPriceTag::getFwVersion, t1.getFwTarget()).set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getLastOnlineTime, new Date()).eq(EptPriceTag::getTagCode, t1.getTagCode());
                        priceTagService.update(tWrapper);
                    });
                }
                // 固件升级失败处理

            });
            return;
        }

        // 闪灯
        if (object.getTaskFlag() == 2) {
            log.info("LIGHT TASK: {}", object);
        }
    }
}