package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.modules.station.bo.StationInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @description: 处理基站上报
 * @author: Mao
 * @create: 2021-10-09 16:49
 */
@Service("stationInfo")
public class StationInfoHandler implements MqttMessageHandler {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private IEptStationService stationService;

    @Override
    public void process(JSONObject jo) {
        StationInfo info = JSONUtil.toBean(jo, StationInfo.class);

        EptStation station = stationService.lambdaQuery().eq(EptStation::getStationNum, info.getStationNum()).one();

        if (station == null) {
            info.setTime(new Date());
            redisCache.setCacheMapValue(RedisKey.STATION_NEWS, info.getStationNum(), info);
        } else {
            station.setStationIp(info.getStationIp());
            station.setMac(info.getMac());
            station.setStatus("0"); //Nov 23，2022 Wed 15:28
            stationService.updateById(station);
        }
    }
}
