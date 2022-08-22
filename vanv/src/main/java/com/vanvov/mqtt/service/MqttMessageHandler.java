package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;

public interface MqttMessageHandler {

    void process(JSONObject jo);
}
