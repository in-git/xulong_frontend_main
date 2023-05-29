package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;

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

    private final HashSet<String> clients = new HashSet<>();

    @Override
    public void process(JSONObject jo) {

        String id = jo.getString("clientid");
        // 过滤重复消息
        synchronized (MQStationEventHandler.class) {
            if (clients.contains(id)) return;
        }
        clients.add(id);
        try {
            LambdaUpdateChainWrapper<EptStation> wrapper = stationService.lambdaUpdate();
            if (jo.containsKey("disconnected_at")) {
                wrapper.set(EptStation::getStatus, OnlineStatus.OFF_LINE);
            } else {
                wrapper.set(EptStation::getStatus, OnlineStatus.ON_LINE);
            }
            // 更新状态
            wrapper.eq(EptStation::getStationNum, id).update();
        } finally {
            clients.remove(id);
        }

    }
}