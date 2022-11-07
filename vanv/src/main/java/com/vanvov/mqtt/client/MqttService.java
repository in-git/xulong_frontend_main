package com.vanvov.mqtt.client;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @description: mqtt服务
 * @author: Mao
 * @create: 2021-10-09 15:53
 */
@Slf4j
@Component
public class MqttService {

    @Autowired
    private MqttProperties properties;

    @Autowired
    private MqttMessageCallback callBack;

    private MqttClient client = null;

    public boolean send(String topic, String payload) {
        MqttMessage message = new MqttMessage(payload.getBytes());
        message.setQos(0); //为解决“下发过多/过快”的问题，2->1 on Oct 26, 2022 Wed 8:49

        try {
            ///client.publish(topic, message);
            MqttTopic mqttTopic = client.getTopic(topic); ///
            mqttTopic.publish(message); //MqttDeliveryToken deliveryToken = ... ///
            //log.info("-------->Topic: {}\tData: {}", topic, payload); //On Nov 07, 2022 Mon 09:43
            return true;
        } catch (MqttException e) {
            log.error("mqtt发送消息失败", e);
        }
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
        } catch (MqttException me) {
            log.error("mqtt连接失败:{}", me);
        }
    }

    private MqttConnectOptions getOptions() {
        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setUserName(properties.getUsername());
        if (StringUtils.isNotBlank(properties.getPassword()))
            connOpts.setPassword(properties.getPassword().toCharArray());
        connOpts.setMaxInflight(1000); //支持同时发送的消息数为1000（Added on Oct 26, 2022 Wed 12:19）
        // 保留会话
        connOpts.setConnectionTimeout(10);
        connOpts.setKeepAliveInterval(60); //20->60，on Oct 31, 2022 14:56（近期频繁发生“Timed out as no activity, keepAlive=...”的问题MQTTException引起mqtt连接丢失）
        connOpts.setCleanSession(true);
        connOpts.setAutomaticReconnect(true);
        return connOpts;
    }
}
