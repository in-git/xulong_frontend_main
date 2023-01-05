package com.vanvov.mqtt.listen;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.annotation.AuthIgnore;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 监听上下线事件
 * @author: Mao
 * @create: 2021-10-09 15:14
 */
@Slf4j
@RestController
@RequestMapping("/mqtt")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MqttWebListenController {
    private final IEptStationService iEptStationService;

    @AuthIgnore
    @PostMapping("/listen")
    public void listen(@RequestBody JSONObject object) {
        String station = object.getString("clientid");
        String action = object.getString("event");

        log.info("{}发生事件{}", station, action);
        if ("client.connected".equals(action)) { //上线
            iEptStationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.ON_LINE.getValue()).eq(EptStation::getStationNum, station).update();
            return;
        }
        if ("client.disconnected".equals(action)) { //离线
            iEptStationService.lambdaUpdate().set(EptStation::getStatus, OnlineStatus.OFF_LINE.getValue()).eq(EptStation::getStationNum, station).update();
        }
    }
}
