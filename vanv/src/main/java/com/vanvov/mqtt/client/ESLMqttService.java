package com.vanvov.mqtt.client;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description MQTT客户端抽象类
 * @date 2023/4/26
 */
@Slf4j
public abstract class ESLMqttService extends MqttClient implements MqttCallbackExtended {
    private final String uri;
    private final String[] topicFilters;

    public ESLMqttService(@NotNull String uri, @NotNull String clientId, @NotNull MemoryPersistence memory, String[] topicFilters) throws MqttException {
        super(uri, clientId, memory);
        this.uri = uri;
        this.topicFilters = topicFilters;
    }

    /**
     * @param topic 主题
     * @param bytes 内容
     */
    abstract boolean send(String topic, byte[] bytes);

<<<<<<< HEAD
=======

>>>>>>> 3e8020792e8b3277d5bfe33f0d6f90cd6a710fe6
    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        if (reconnect) {
            log.info("mqtt重连成功，准备重新订阅...");
            if (this.isConnected()) {
                try {
                    this.subscribe(topicFilters);
                    log.info("mqtt订阅成功：{}", Arrays.toString(topicFilters));
                } catch (MqttException e) {
                    log.error("mqtt订阅失败", e);
                }
            } else {
                log.error("mqtt订阅失败，客户端未连接");
            }
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.error("mqtt连接丢失", cause);
    }

    private MqttConnectOptions getOptions(@NotNull String username, String password) {
        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setUserName(username);
        if (password != null && password.length() > 0) {
            connOpts.setPassword(password.toCharArray());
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

    public void init(@NotNull String username, String password) {
        MqttConnectOptions options = getOptions(username, password);
        try {
            this.connect(options);
<<<<<<< HEAD
=======
	    this.setCallback(this);
>>>>>>> 3e8020792e8b3277d5bfe33f0d6f90cd6a710fe6
        } catch (MqttException e) {
            log.error("mqtt连接错误 {}", uri, e);
        }
        try {
            this.subscribe(topicFilters);
        } catch (MqttException e) {
            log.error("mqtt订阅错误 {} => {}", uri, Arrays.toString(topicFilters), e);
        }
        log.info("mqtt连接:{} username:{} pwd:{} => {}", uri, username, password, Arrays.toString(topicFilters));
    }
}
