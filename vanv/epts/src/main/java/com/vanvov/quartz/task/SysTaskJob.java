package com.vanvov.quartz.task;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.common.mqtt.topic.gateway.GwApi;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 定时任务
 * @date 2022/12/15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("sysTask")
public class SysTaskJob {
    private final IEptStationService iEptStationService;
    private final IEptPriceTagService iEptPriceTagService;
    private final IEptMediaDeviceService iEptMediaDeviceService;
    private final IEptSaasMapService iEptSaasMapService;
    private final IEptSendQueueService iEptSendQueueService;
    private final IEptMediaQueueService iEptMediaQueueService;
    private final IEptResourceLibraryService iEptResourceLibraryService;
    private final MqttService mqttService;
    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    /**
     * @param offline 离线
     * @param timeout 超时
     */
    public void timer(Integer offline, Integer timeout) {
        // 自动审核素材
        iEptResourceLibraryService.auto_through(5);
        // 迁移历史数据
        iEptSendQueueService.moveToHistory(7);

        // 以当前时间为基点往前N分钟,默认20分钟
        LocalDateTime online = LocalDateTime.now().minusMinutes(offline > 0 ? offline : 20);

        // 早于online且状态为在线设置为离线
        iEptStationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.OFF_LINE).eq(EptStation::getStatus, OnlineStatus.ON_LINE).and(wr -> wr.lt(EptStation::getUpdateTime, online).or(rt -> rt.isNull(EptStation::getUpdateTime).lt(EptStation::getCreateTime, online))).update();
        iEptPriceTagService.lambdaUpdate().set(EptPriceTag::getStatus, OnlineStatus.OFF_LINE).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).lt(EptPriceTag::getLastOnlineTime, online).update();
        iEptMediaDeviceService.lambdaUpdate().set(EptMediaDevice::getStatus, OnlineStatus.OFF_LINE).eq(EptMediaDevice::getStatus, OnlineStatus.ON_LINE).lt(EptMediaDevice::getLastOnlineTime, online).update();

        List<EptSendQueue> queues = iEptSendQueueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getTagCode, EptSendQueue::getDeptId, EptSendQueue::getSendTime, EptSendQueue::getRetryTimes)
                // 待下发、已下发、更新中
                .in(EptSendQueue::getStatus, QueueStatus.READY, QueueStatus.SENDING, QueueStatus.UPDATING).list();
        // 检测超时
        if (queues != null && !queues.isEmpty()) {
            // 以当前时间为基点往前N分钟,默认15分钟
            final LocalDateTime tm = LocalDateTime.now().minusMinutes(timeout > 0 ? timeout : 15);
            List<EptSendQueue> queueList = queues.stream().filter(Objects::nonNull).filter(t -> DateTimeUtils.dateToDateTime(t.getSendTime()).isBefore(tm)).peek(t -> {
                t.setStatus(QueueStatus.TIMEOUT);
                if (QueueStatus.READY.equals(t.getStatus())) {
                    t.setErr(QueueError.NOT_SEND);
                } else if (QueueStatus.SENDING.equals(t.getStatus())) {
                    t.setErr(QueueError.UNANSWERED);
                } else {
                    LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                    wrapper.select(EptPriceTag::getTagId).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).eq(EptPriceTag::getTagCode, t.getTagCode());
                    if (iEptPriceTagService.count(wrapper) == 0) {
                        t.setErr(QueueError.OFFLINE);
                    }
                }
            }).collect(Collectors.toList());
            if (!queueList.isEmpty()) {
                iEptSendQueueService.updateBatchById(queueList);
            }
        }

        List<EptMediaQueue> mediaQueues = iEptMediaQueueService.lambdaQuery().select(EptMediaQueue::getQueueId, EptMediaQueue::getDeptId, EptMediaQueue::getSendTime, EptMediaQueue::getRetryTimes)
                // 更新中
                .eq(EptMediaQueue::getStatus, QueueStatus.UPDATING).list();
        if (mediaQueues != null && !mediaQueues.isEmpty()) {
            // 以当前时间为基点往前N分钟,默认15分钟
            final LocalDateTime tm = LocalDateTime.now().minusMinutes(timeout > 0 ? timeout : 15);
            List<EptMediaQueue> queueList = mediaQueues.stream().filter(Objects::nonNull).filter(t -> DateTimeUtils.dateToDateTime(t.getSendTime()).isBefore(tm)).peek(t -> t.setStatus(QueueStatus.TIMEOUT)).collect(Collectors.toList());
            if (!queueList.isEmpty()) {
                iEptMediaQueueService.updateBatchById(queueList);
            }
        }

        // 组网基站离线
        RedisCacheService redisCacheService = SpringUtils.getBean(RedisCacheService.class);
        // 离线基站
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getStationNum, EptStation::getBelongSn).isNotNull(EptStation::getBelongSn).eq(EptStation::getStatus, OnlineStatus.OFF_LINE);
        iEptStationService.list(wrapper).forEach(t -> {
            Map<String, Object> object;
            if (redisCacheService.hashKey(RedisKey.JSON_STATION_OFFLINE, t.getStationNum())) {
                object = redisCacheService.getHash(RedisKey.JSON_STATION_OFFLINE, t.getStationNum());
            } else {
                object = new HashMap<>();
            }
            object.put("belong", t.getBelongSn());
            redisCacheService.addHash(RedisKey.JSON_STATION_OFFLINE, t.getStationNum(), object);
        });

        Map<String, Map<String, Object>> OFFLINE = redisCacheService.getHashAll(RedisKey.JSON_STATION_OFFLINE);
        if (!OFFLINE.isEmpty()) {
            for (Map.Entry<String, Map<String, Object>> entry : OFFLINE.entrySet()) {
                Map<String, Object> value = entry.getValue();
                // 当前时间
                LocalDateTime dateTime = LocalDateTime.now();
                long now = dateTime.toEpochSecond(ZoneOffset.of("+8"));
                // 上报时间
                long sec = Long.parseLong(value.getOrDefault("sec", now).toString());
                if (sec <= now) {
                    String string = entry.getKey();
                    Byte belong = (Byte) value.get("belong");
                    // 下发通知
                    GwApi object = new GwApi();
                    object.setStationNum(string);
                    object.setBelongSn(belong);
                    object.setReqTarget((byte) 0);
                    logger.info("OFFLINE 主题：{}  内容:{} --> {}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue), mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue)));
                    // 下次推送在15分钟以后
                    value.put("sec", now + 15 * 60);
                    redisCacheService.addHash(RedisKey.JSON_STATION_OFFLINE, string, value);
                }
            }
        }

        // 已删除的离线基站重新上报
        RedisCache redisCache = SpringUtils.getBean(RedisCache.class);
        // 重新上线
        Map<String, Map<String, Long>> mMap = redisCache.getCacheMap(RedisKey.JSON_STATION_DELETE);
        if (mMap == null || mMap.isEmpty()) return;
        LocalDateTime now = LocalDateTime.now();
        // 通知基站重新上报
        long sec = (now.plusMinutes(3).toEpochSecond(ZoneOffset.of("+8")));
        for (Map.Entry<String, Map<String, Long>> entry : mMap.entrySet()) {
            String string = entry.getKey();
            Map<String, Long> value = entry.getValue();

            long times = value.getOrDefault("times", 0L);
            // 超过次数,移除出列表
            if (times > 30) {
                logger.info("已超过30次，移除出通知列表 {}", string);
                redisCache.deleteMapField(RedisKey.JSON_STATION_DELETE, string);
                continue;
            }
            LocalDateTime tm = LocalDateTime.ofEpochSecond(value.get("sec"), 0, ZoneOffset.of("+8"));
            if (tm.isBefore(now)) {
                // 大于5次通知时间延长
                sec = times > 5 ? (sec + ((times - 5) * 15 * 60)) : sec;

                value.put("sec", sec);
                value.put("times", times + 1);
                redisCache.setCacheMapValue(RedisKey.JSON_STATION_DELETE, string, value);
                // 下发通知
                GwApi object = new GwApi();
                object.setStationNum(string);
                object.setBelongSn((byte) 0);
                object.setReqTarget((byte) 0);
                logger.info("RESET 主题：{}  内容:{} --> {}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue), mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue)));
            }
        }
    }

    /**
     * 定时消息重推
     */
    public void notice() {
        iEptSaasMapService.noticeRetry();
    }
}