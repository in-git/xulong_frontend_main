package com.vanvov.mqtt.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.modules.common.mqtt.topic.NoticeGwPush;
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
    private void initMQTT(int num, String str) {
        String uri = properties.getUrl();
        String username = properties.getUsername();
        String password = properties.getPassword();
        String[] strArrayTopics = properties.getTopic().split(",");
        int size = 0;
        try {
            AnnularContainer<ESLMqttClient> object;
            AnnularContainer<ESLMqttClient> current = null;
            for (int i = 0; i < num; i++) {
                ESLMqttClient mqtt = new ESLMqttClient(uri, "svr_" + StrUtils.snowId(), new MemoryPersistence(), strArrayTopics);
                mqtt.init(username, password);
                size++;
                object = new AnnularContainer<>(mqtt);
                if (i == 0) {
                    container = object;
                } else {
                    current.next(object);
                    if (i == num - 1) {
                        object.next(container);
                    }
                }
                current = object;
            }
        } catch (MqttException e) {
            log.error("mqtt{}失败", str, e);
        }
        log.info("{} {} 个客户端", str, size);
    }

    /**
     * 初始化
     */
    public final void init() {
        initMQTT(properties.getClients(), "初始化");
        // 通知基站上报消息
        iEptStationService.lambdaQuery().select(EptStation::getStationNum).isNotNull(EptStation::getStationNum).list().stream().map(t -> {
            NoticeGwPush topic = new NoticeGwPush();
            topic.setStationNum(t.getStationNum());
            return topic;
        }).forEach(topic -> send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue)));
    }

    /**
     * @param num 数量
     */
    public final void clients(int num) {
        //TODO 环形容器的增加新成员
        initMQTT(num, "增加");
    }

    /**
     * 环状使用在线客户端发送消息
     *
     * @param topic 主题
     * @param bytes 数据
     */
    public final synchronized boolean send(String topic, byte[] bytes) {
        ESLMqttClient mqtt;
        int hashCode = container.hashCode();
        do {
            mqtt = container.getObject();
            container = container.getNext();
        } while (!mqtt.isConnected() && hashCode != container.hashCode());
        return mqtt.isConnected() && mqtt.send(topic, bytes);
    }
}