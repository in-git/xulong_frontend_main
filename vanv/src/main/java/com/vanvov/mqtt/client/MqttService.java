package com.vanvov.mqtt.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.modules.common.mqtt.topic.GwApi;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Component;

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
    private final IEptStationService iEptStationService;
    private volatile AnnularContainer<ESLMqttClient> container;

    /**
     * 实例化MQTT客户端
     *
     * @param num 数量
     */
    private synchronized void initMQTT(int num, AnnularContainer<ESLMqttClient> current) {
        String uri = properties.getUrl();
        String username = properties.getUsername();
        String password = properties.getPassword();
        String[] strArrayTopics = properties.getTopic().split(",");

        int size = 0;
        ESLMqttClient mqtt;
        AnnularContainer<ESLMqttClient> object;
        for (int i = 0; i < num; i++) {
            try {
                mqtt = new ESLMqttClient(uri, "svr_" + StrUtils.snowId(), new MemoryPersistence(), strArrayTopics);
                mqtt.init(username, password);
                size++;
                object = new AnnularContainer<>(mqtt);
                if (current == null) {
                    container = object;
                } else {
                    if (i == num - 1) {
                        object.next(container);
                    }
                    current.next(object);
                }
                current = object;
            } catch (MqttException | RuntimeException e) {
                log.error("MQTT实例化失败 {}", i, e);
            }
        }
        log.info("成功实例化[{}]个客户端", size);
    }

    /**
     * 初始化
     */
    public final void init() {
        initMQTT(properties.getClients(), null);
        // 通知基站上报消息
        iEptStationService.lambdaQuery().select(EptStation::getStationNum).isNotNull(EptStation::getStationNum).list().stream().map(t -> {
            GwApi topic = new GwApi();
            topic.setStationNum(t.getStationNum());
            topic.setReqTarget((byte) 0);
            return topic;
        }).forEach(topic -> {
            log.info("[INIT] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
            send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue));
        });
    }

    /**
     * @param num 数量
     */
    public final void clients(int num) {
        if (container == null) {
            initMQTT(num, null);
            return;
        }
        int hashCode = container.hashCode();
        AnnularContainer<ESLMqttClient> next = container.getNext();
        while (next != null && hashCode != container.hashCode()) {
            next = container.getNext();
        }
        initMQTT(num, next);
    }

    /**
     * 环状使用在线客户端发送消息
     *
     * @param topic 主题
     * @param bytes 数据
     */
    public final synchronized boolean send(String topic, byte[] bytes) {
        if (container == null) {
            log.error("{} 未初始化MQTT客户端", topic);
            return false;
        }
        AnnularContainer<ESLMqttClient> mContainer = container;
        ESLMqttClient mqtt;
        int hashCode = container.hashCode();
        do {
            mqtt = container.getObject();
            container = container.getNext();
        } while (container != null && !mqtt.isConnected() && hashCode != container.hashCode());
        if (container == null) {
            container = mContainer;
        }
        return mqtt.isConnected() && mqtt.send(topic, bytes);
    }
}