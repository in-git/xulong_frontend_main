package com.vanvov.modules.v2.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.v2.common.mqtt.domain.MQStationInfo;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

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
        EptStation eptStation = stationService.getOne(new LambdaQueryWrapper<EptStation>().eq(EptStation::getStationNum, object.getStationNum()));
        if (eptStation == null) {
            log.warn("基站[" + object.getStationNum() + "]不存在或更新错误", object);
            object.setTime(new Date());
            redisCache.setCacheMapValue(RedisKey.STATION_NEWS, object.getStationNum(), object);
            return;
        }
        // 更新
        stationService.lambdaUpdate()
                .set(EptStation::getStationIp, object.getStationIp())
                .set(EptStation::getMac, object.getMac())
                .set(EptStation::getStatus, OnlineStatus.ON_LINE.getValue())
                .eq(EptStation::getStationNum, object.getStationNum())
                .update();
    }
}
