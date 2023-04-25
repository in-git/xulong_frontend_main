package com.vanvov.mqtt.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @description: mqtt服务
 * @author: Mao
 * @create: 2021-10-09 15:53
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class MqttService {

    private final MqttProperties properties;

    private final MqttMessageCallback callBack;

    private MqttClient client;

    public boolean send(String topic, byte[] bytes) {
        if (client.isConnected()) {
            try {
                MqttTopic mqttTopic = client.getTopic(topic);
                mqttTopic.publish(bytes, 0, false);
                return true;
            } catch (MqttException e) {
                log.error("mqtt发送消息失败", e);
            }
        }
        log.error("未连接: {}", topic);
        return false;
    }

    public void subscribe() {
        if (client != null && client.isConnected()) {
            String[] strArrayTopics = properties.getTopic().split(",");
            try {
                client.subscribe(strArrayTopics);
                log.info("mqtt订阅成功：{}", Arrays.toString(strArrayTopics));
            } catch (MqttException e) {
                log.error("mqtt订阅失败", e);
            }
        } else {
            log.error("mqtt订阅失败，客户端未连接");
        }
    }

    public void init() {
        MemoryPersistence persistence = new MemoryPersistence();
        try {
            client = new MqttClient(properties.getUrl(), properties.getClientId(), persistence);
            // MQTT 连接选项
            MqttConnectOptions connOpts = this.getOptions();
            // 设置回调
            callBack.setService(this);
            client.setCallback(callBack);
            // 建立连接
            client.connect(connOpts);
            log.info("mqtt连接:{}", properties.getUrl());
            //订阅
            client.subscribe(properties.getTopic().split(","));
        } catch (MqttException e) {
            log.error("mqtt连接失败:", e);
        }
    }

    private MqttConnectOptions getOptions() {
        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setUserName(properties.getUsername());

        if (StringUtils.isNotBlank(properties.getPassword())) {
            connOpts.setPassword(properties.getPassword().toCharArray());
        }
        // 最大并发消息发送量
        connOpts.setMaxInflight(1000);
        // 超时
        connOpts.setConnectionTimeout(60);
        // 心跳
        connOpts.setKeepAliveInterval(30);
        // 保留会话
        connOpts.setCleanSession(true);
        // 自动重连
        connOpts.setAutomaticReconnect(true);

        return connOpts;
    }
}