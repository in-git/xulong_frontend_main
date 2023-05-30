package com.vanvov.mqtt.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.mqtt.service.MqttMessageHandler;
import com.vanvov.mqtt.service.MqttMessageHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/4/26
 */
@Slf4j
public class ESLMqttClient extends ESLMqttService {
    private final Pattern pattern = Pattern.compile("svr_\\d{19}$");

    public ESLMqttClient(@NotNull String uri, @NotNull String clientId, @NotNull MemoryPersistence memory, String[] topicFilters) throws MqttException {
        super(uri, clientId, memory, topicFilters);
    }

    @Override
    public boolean send(String topic, byte[] bytes) {
        if (this.isConnected()) {
            try {
                MqttTopic mqttTopic = this.getTopic(topic);
                mqttTopic.publish(bytes, 1, false);
                return true;
            } catch (MqttException e) {
                log.error("mqtt发送消息失败", e);
            }
        }
        return false;
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        byte[] payload = message.getPayload();
        if (payload.length == 0) {
            log.warn("没有发送任何消息 {}", topic);
            return;
        }
        String msg = new String(payload);

        if (!JSON.isValidObject(msg)) {
            log.error("无效的JSON格式 {} => {}", topic, msg);
            return;
        }

        String action = "event";
        JSONObject object = JSON.parseObject(msg);
        // 客户端上下线
        if (topic.endsWith("connected")) {
            String clientid = object.getString("clientid");
            if (pattern.matcher(clientid).matches()) {
                log.info("SVR: {} --> {}", clientid, msg);
                return;
            }
        } else {
            action = object.getString("action");
        }

        MqttMessageHandler handler = MqttMessageHandlerFactory.getHandler(action);
        if (handler == null) {
            log.warn("未订阅的主题消息 {} : {}", topic, message);
            return;
        }

        try {
            handler.process(object);
        } catch (Exception e) {
            log.error("{} mqtt处理主题错误!", getClientId(), e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken iMqttDeliveryToken) {
        //发送成功就ok
    }
}
