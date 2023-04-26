package com.vanvov.mqtt.client;

import com.vanvov.modules.common.utils.StrUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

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
    private final ConcurrentHashMap<Integer, ESLMqttClient> clients = new ConcurrentHashMap<>();
    private int max;

    public void init() {
        String uri = properties.getUrl();
        String username = properties.getUsername();
        String password = properties.getPassword();
        String[] strArrayTopics = properties.getTopic().split(",");
        max = properties.getClients() == null ? 5 : properties.getClients();
        try {
            for (int i = 0; i < max; i++) {
                ESLMqttClient mqtt = new ESLMqttClient(uri, "svr_" + StrUtils.snowId(), new MemoryPersistence(), strArrayTopics);
                mqtt.init(username, password);
                clients.put(i, mqtt);
            }
        } catch (MqttException e) {
            log.error("mqtt初始化失败", e);
        }
        log.info("初始化 {} 个客户端", clients.size());
    }

    public boolean send(String topic, byte[] bytes) {
        int num = (int) (Math.random() * max);
        ESLMqttClient mqtt = clients.get(num);
        if (!mqtt.isConnected()) {
            for (ESLMqttClient value : clients.values()) {
                if (value.isConnected()) {
                    mqtt = value;
                    break;
                }
            }
        }
        if (mqtt.isConnected()) {
            try {
                MqttTopic mqttTopic = mqtt.getTopic(topic);
                mqttTopic.publish(bytes, 1, false);
                return true;
            } catch (MqttException e) {
                log.info("mqtt:{} 发送消息失败", mqtt.getClientId(), e);
            }
        }
        return false;
    }
}