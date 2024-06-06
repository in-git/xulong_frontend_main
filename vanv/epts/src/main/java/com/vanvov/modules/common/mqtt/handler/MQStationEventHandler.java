package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站上下线事件
 * @date 2023/5/29
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("event")
public class MQStationEventHandler implements MqttMessageHandler {
    private final IEptStationService stationService;
    private final RedisCacheService redisCacheService;

    @Override
    public void process(JSONObject jo) {
        // https://www.emqx.io/docs/zh/latest/observability/mqtt-system-topics.html
        String id = jo.getString("clientid");
        if (jo.containsKey("disconnected_at")) {
            stationService.listen(id, OnlineStatus.OFF_LINE, show -> {
                if (show) log.info("client {} disconnected.", id);
            });
            //1) 删除白名单状态
            redisCacheService.deleteObject(RedisKey.GROUP_STATION_WHITE_RECV + id);
            //2) 移除白名单缓存
            redisCacheService.deleteObject(RedisKey.GROUP_STATION_WHITE_ACROSS + id);
            redisCacheService.deleteObject(RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + id);
        } else {
            stationService.listen(id, OnlineStatus.ON_LINE, show -> {
                if (show) log.info("client {} connected.", id);
            });
        }
    }

}