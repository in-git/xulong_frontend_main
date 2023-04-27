package com.vanvov.mqtt.client;

import com.vanvov.modules.common.utils.StrUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttException;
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
<<<<<<< HEAD
    private int max;

    public void init() {
=======

    /**
     * 实例化MQTT客户端
     *
     * @param num 数量
     */
    private void initMQTT(int num, String str) {
>>>>>>> 3e8020792e8b3277d5bfe33f0d6f90cd6a710fe6
        String uri = properties.getUrl();
        String username = properties.getUsername();
        String password = properties.getPassword();
        String[] strArrayTopics = properties.getTopic().split(",");
<<<<<<< HEAD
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
=======
        try {
            for (int i = 0; i < num; i++) {
                ESLMqttClient mqtt = new ESLMqttClient(uri, "svr_" + StrUtils.snowId(), new MemoryPersistence(), strArrayTopics);
                mqtt.init(username, password);
                clients.put(i, mqtt);
>>>>>>> 3e8020792e8b3277d5bfe33f0d6f90cd6a710fe6
            }
        } catch (MqttException e) {
            log.error("mqtt{}失败", str, e);
        }
        log.info("{} {} 个客户端", str, clients.size());
    }
<<<<<<< HEAD
=======

    /**
     * 初始化
     */
    public final void init() {
        initMQTT(properties.getClients(), "初始化");
    }

    /**
     * @param num 数量
     */
    public final void clients(int num) {
        initMQTT(num, "增加");
    }

    public final boolean send(String topic, byte[] bytes) {
        int num = (int) (Math.random() * clients.size());
        ESLMqttClient mqtt = clients.get(num);
        if (!mqtt.isConnected()) {
            for (ESLMqttClient value : clients.values()) {
                if (value.isConnected()) {
                    mqtt = value;
                    break;
                }
            }
        }
        return mqtt.isConnected() && mqtt.send(topic, bytes);
    }
>>>>>>> 3e8020792e8b3277d5bfe33f0d6f90cd6a710fe6
}