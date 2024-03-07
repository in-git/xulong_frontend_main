package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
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
@Service("rspStatus")
public class MQStationRespHandler implements MqttMessageHandler {
    @Override
    public void process(JSONObject jo) {
        String num = jo.getString("stationNum");
        String content = jo.getString("rspStatus");
        log.info("{}===> {}", num, content);
    }
}