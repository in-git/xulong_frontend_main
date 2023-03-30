package com.vanvov.mqtt.client;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @description: mqtt配置参数
 * @author: Mao
 * @create: 2021-10-09 15:54
 */
@Data
@Component
@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {

    private String url;

    private String clientId;

    private String mqttUsername;

    private String mqttPassword;

    private String topic;
}