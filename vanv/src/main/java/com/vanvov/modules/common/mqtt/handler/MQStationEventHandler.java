package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.enums.OnlineStatus;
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

    @Override
    public void process(JSONObject jo) {
        // https://www.emqx.io/docs/zh/latest/observability/mqtt-system-topics.html
        String id = jo.getString("clientid");
        if (jo.containsKey("disconnected_at")) {
            stationService.listen(id, OnlineStatus.OFF_LINE, show -> {
                if (show) log.info("client {} disconnected.", id);
            });
        } else {
            stationService.listen(id, OnlineStatus.ON_LINE, show -> {
                if (show) log.info("client {} connected.", id);
            });
        }
    }

}