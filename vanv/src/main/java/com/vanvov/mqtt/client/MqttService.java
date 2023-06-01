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
    private volatile int current = 0;

    /**
     * 实例化MQTT客户端
     *
     * @param num 数量
     */
    private void initMQTT(int num, String str) {
        String uri = properties.getUrl();
        String username = properties.getUsername();
        String password = properties.getPassword();
        String[] strArrayTopics = properties.getTopic().split(",");
        try {
            for (int i = 0; i < num; i++) {
                ESLMqttClient mqtt = new ESLMqttClient(uri, "svr_" + StrUtils.snowId(), new MemoryPersistence(), strArrayTopics);
                mqtt.init(username, password);
                clients.put(i, mqtt);
            }
        } catch (MqttException e) {
            log.error("mqtt{}失败", str, e);
        }
        log.info("{} {} 个客户端", str, clients.size());
    }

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

    public final synchronized boolean send(String topic, byte[] bytes) {
        ESLMqttClient mqtt = clients.get(current);
        // 已断开连接
        if (!mqtt.isConnected()) {
            int index = current;
            // 往后查询
            for (int i = current + 1; i < clients.size(); i++) {
                mqtt = clients.get(i);
                if (mqtt.isConnected()) {
                    current = i;
                    break;
                }
            }
            // 查找前半段
            if (!mqtt.isConnected()) {
                current = 0;
                for (int i = 0; i < index; i++) {
                    mqtt = clients.get(i);
                    if (mqtt.isConnected()) {
                        current = i;
                        break;
                    }
                }
            }
        } else {
            current++;
        }
        current = current == clients.size() ? 0 : current;
        return mqtt.isConnected() && mqtt.send(topic, bytes);
    }
}