package com.vanvov.mqtt.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.mqtt.service.MqttMessageHandler;
import com.vanvov.mqtt.service.MqttMessageHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Component;

/**
 * @description: mqtt消息回调
 * @author: Mao
 * @create: 2021-10-09 15:57
 */
@Slf4j
@Component
public class MqttMessageCallback implements MqttCallbackExtended {

    private MqttService mqttService;

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        if (reconnect) {
            log.info("mqtt重连成功，准备重新订阅...");
            mqttService.subscribe();
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        //会自动重连
        log.error("mqtt连接丢失", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        byte[] payload = message.getPayload();
        if (payload.length == 0) {
            log.warn("没有发送任何消息 {}", topic);
            return;
        }

        String msg = new String(payload);

        log.debug("topic:{}; message:{}", topic, msg);
        JSONObject object;
        try {
            object = JSON.parseObject(msg);
        } catch (JSONException e) {
            log.error("JSON_PARSE_ERROR: {}", msg);
            return;
        }
        String action = object.getString("action");
        MqttMessageHandler handler = MqttMessageHandlerFactory.getHandler(action);

        if (handler == null) {
            log.warn("未订阅的主题消息 {} : {}", topic, message);
            return;
        }
        try {
            handler.process(object);
        } catch (Exception e) {
            log.error("mqtt处理主题错误!", e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        //发送成功就ok
    }

    public void setService(MqttService mqttService) {
        this.mqttService = mqttService;
    }
}
