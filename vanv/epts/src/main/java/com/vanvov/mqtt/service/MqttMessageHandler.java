package com.vanvov.mqtt.service;

import com.alibaba.fastjson2.JSONObject;

/**
 * 根据 不同的主题转发到不同的消息处理器
 */
public interface MqttMessageHandler {
    /**
     * @param jo 接收到的消息
     */
    void process(JSONObject jo);
}
