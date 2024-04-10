package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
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
import java.util.concurrent.TimeUnit;

/**
 * @description: 处理基站上报
 * @author: Mao
 * @create: 2021-10-09 16:49
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("stationInfo")
public class MQStationInfoHandler implements MqttMessageHandler {
    private final RedisCache redisCache;
    private final IEptStationService stationService;

    @Override
    public void process(JSONObject jo) {
        MQStationInfo object = jo.toJavaObject(MQStationInfo.class);
        if (StringUtils.isBlank(object.getStationNum())) {
            log.warn("基站编号丢失 {}", jo);
            return;
        }
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptStation::getStationNum, object.getStationNum());
        EptStation station = stationService.getOne(wrapper);
        if (station == null) {
            log.warn("未知基站[" + object.getStationNum() + "]", object);
            object.setTime(new Date());
            redisCache.setCacheMapValue(RedisKey.JSON_STATION_NEWS, object.getStationNum(), object);
            // 从已删除列表中移除
            redisCache.deleteMapField(RedisKey.JSON_STATION_DELETE, object.getStationNum());
            return;
        }
        // 更新基站在线状态
        LambdaUpdateWrapper<EptStation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(EptStation::getStationIp, object.getStationIp())
                .set(EptStation::getMac, object.getMac())
                .set(EptStation::getFwVersion, object.getVersion())
                .set(EptStation::getStatus, OnlineStatus.ON_LINE)
                .set(EptStation::getUpdateTime, LocalDateTime.now())
                .eq(EptStation::getStationNum, object.getStationNum());

        stationService.update(updateWrapper);
        // 标记基站在线
        redisCache.setCacheObject(RedisKey.GROUP_STATION_STATE + object.getStationNum(), OnlineStatus.ON_LINE.getValue(), 30, TimeUnit.MINUTES);
        // 从离线列表中移除
        redisCache.deleteMapField(RedisKey.JSON_STATION_OFFLINE, object.getStationNum());
    }
}