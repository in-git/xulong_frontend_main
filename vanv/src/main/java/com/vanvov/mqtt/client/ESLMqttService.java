package com.vanvov.mqtt.client;

import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description MQTT客户端抽象类
 * @date 2023/4/26
 */
public abstract class ESLMqttService extends MqttClient implements MqttCallbackExtended {
    private final String uri;
    private final String[] topicFilters;

    protected final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    public ESLMqttService(@NotNull String uri, @NotNull String clientId, @NotNull MemoryPersistence memory, String[] topicFilters) throws MqttException {
        super(uri, clientId, memory);
        this.uri = uri;
        this.topicFilters = topicFilters;
    }

    /**
     * @param topic 主题
     * @param bytes 内容
     */
    abstract public boolean send(String topic, byte[] bytes);

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        if (reconnect) {
            logger.info("mqtt重连成功，准备重新订阅... {}", getClientId());
            if (this.isConnected()) {
                try {
                    this.subscribe(topicFilters);
                    logger.info("mqtt订阅成功：{} {}", getClientId(), Arrays.toString(topicFilters));
                } catch (MqttException e) {
                    logger.error("mqtt订阅失败 {}", getClientId(), e);
                }
            } else {
                logger.error("mqtt订阅失败，客户端未连接 {}", getClientId());
            }
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        logger.error("mqtt连接丢失{}", getClientId(), cause);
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
            this.setCallback(this);
            this.subscribe(topicFilters);
        } catch (MqttException e) {
            logger.error("mqtt连接/订阅错误错误 {} {} => {}", getClientId(), uri, Arrays.toString(topicFilters), e);
        }
        logger.info("mqtt连接:{} username:{} pwd:{} => {}", uri, username, password, Arrays.toString(topicFilters));
    }
}