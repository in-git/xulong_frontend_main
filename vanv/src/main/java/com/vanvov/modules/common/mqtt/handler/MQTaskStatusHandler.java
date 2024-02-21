package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.common.mqtt.domain.MQTaskStatus;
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
import java.util.Date;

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
            log.warn("Not found station on db. {}", jo);
            return;
        }

        if (null == object.getTaskListNull() || ((byte) 0 != object.getTaskListNull())) {
            // 名单状态
            String num = object.getStationNum();
            String RECV = RedisKey.GROUP_STATION_WHITE_RECV + num;
            String ENROLL = RedisKey.GROUP_STATION_WHITE_ENROLL + num;
            if (redisCacheService.hashObject(RECV)) {
                // 清除白名单
                redisCacheService.deleteObject(RECV);
                redisCacheService.deleteObject(ENROLL);
                logger.info("[{}] CANCEL ENROLL_WHITE_NAME. {}", num, object);

                // 推图任务
                String key1 = RedisKey.GROUP_SEND_QUEUE + num;
                // 固件更新
                String key2 = RedisKey.GROUP_SEND_UPGRADE + num;
                // 闪灯任务
                String key3 = RedisKey.GROUP_SEND_LIGHT + num;

                // 非在册名单任务转移
                String NO_ENROLL_QUEUE = RedisKey.GROUP_NOT_ENROLL_QUEUE + num;
                Long qCount = redisCacheService.count(NO_ENROLL_QUEUE);
                if (qCount > 0) {
                    Object[] objects = redisCacheService.lPop(NO_ENROLL_QUEUE, qCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key1, objects);
                }
                String NOT_ENROLL_UPGRADE = RedisKey.GROUP_NOT_ENROLL_UPGRADE + num;
                Long uCount = redisCacheService.count(NOT_ENROLL_UPGRADE);
                if (uCount > 0) {
                    Object[] objects = redisCacheService.lPop(NOT_ENROLL_UPGRADE, uCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key2, objects);
                }
                String NOT_ENROLL_LIGHT = RedisKey.GROUP_NOT_ENROLL_LIGHT + num;
                Long lCount = redisCacheService.count(NOT_ENROLL_LIGHT);
                if (uCount > 0) {
                    Object[] objects = redisCacheService.lPop(NOT_ENROLL_LIGHT, lCount.intValue()).toArray(Object[]::new);
                    redisCacheService.rPushAll(key3, objects);
                }

                // 剩余推图任务
                Long count1 = redisCacheService.count(key1);
                // 剩余固件升级任务
                Long count2 = redisCacheService.count(key2);
                // 剩余闪灯任务
                Long count3 = redisCacheService.count(key3);
                log.info("RECV: {} => {} , {} => {} , {} => {}", key1, count1, key2, count2, key3, count3);
                // 还有任务则发送名单重推
                redisCacheService.publish(num, RedisKey.GROUP_TASK_RUN, count1 + count2 + count3);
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
                    EptSendQueue queue = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getGoodsId).eq(EptSendQueue::getQueueId, queueId).eq(EptSendQueue::getDeptId, deptId).and(wr -> wr.in(EptSendQueue::getStatus, QueueStatus.SENDING, QueueStatus.UPDATING, QueueStatus.TIMEOUT, QueueStatus.CANCEL).ge(EptSendQueue::getSendTime, LocalDateTime.now().minusHours(1))).one();

                    if (queue != null) {
                        // 更新成功
                        if (t.getState() == 0) {
                            // 设置为已更新
                            if (queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update()) {
                                // 主动移除redis缓存
                                redisCacheService.deleteObject(RedisKey.JSON_REF_PRICE_TAG_SEND_QUEUE + queue.getQueueId());
                                // 商品刷新次数
                                goodsService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").eq(EptGoods::getGoodsId, queue.getGoodsId()).update();
                                // 价签刷新次数
                                priceTagService.lambdaUpdate().setSql("refresh_times = IFNULL(refresh_times,0) + 1").set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getLastUpdateTime, new Date()).set(EptPriceTag::getLastOnlineTime, new Date()).eq(EptPriceTag::getTagCode, queue.getTagCode()).eq(EptPriceTag::getDeptId, deptId).update();
                            }
                        }
                        //TODO 状态处理
                        //更新失败处理
                        else {
                            queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.TIMEOUT).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
                            // 主动移除redis缓存
                            redisCacheService.deleteObject(RedisKey.JSON_REF_PRICE_TAG_SEND_QUEUE + queue.getQueueId());
                        }
                    }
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