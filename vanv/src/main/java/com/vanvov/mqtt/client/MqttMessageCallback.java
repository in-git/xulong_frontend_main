package com.vanvov.mqtt.client;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.mqtt.service.MqttMessageHandler;
import com.vanvov.mqtt.service.MqttMessageHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String msg = new String(message.getPayload());
        ///log.info("topic:{}; message:{}", topic, msg); ///信息量大，内容基本无用（夹杂基站状态/心跳包等）
        JSONObject jo = JSONUtil.parseObj(msg);
        String strActionName = jo.getStr("action");
        if (StringUtils.equalsAnyIgnoreCase(strActionName, "priceTagInfo", "eptUpdateReceived")) { ///priceTagUpdated
            //log.info("订阅主题:{}; 接收消息:{}", topic, msg); ///只打印此WEB应用（从基站）订阅的价签“已更新”的消息
            log.debug("{}：{}", topic, msg); //...
        } ///
        MqttMessageHandler handler = MqttMessageHandlerFactory.getHandler(strActionName); //具体而言，反射出如priceTagUpdated对应的PriceTagUpdatedHandler类
        if (handler != null) {
            try {
                handler.process(jo);
            } catch (Exception e) {
                log.error("mqtt业务错误", e);
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        //发送成功就ok
        // Added on Nov 07, 2022 Mon 09:06 as below ...
        //if (token.isComplete()) {
        //    log.info("完成发送消息：{}", token.getMessageId());
        //}
        //String[] strArrayTopics = token.getTopics();
        //String strMessage = "";

        //try {
        //    MqttMessage mqttMessage = token.getMessage();
        //    if (mqttMessage == null) {
        //        log.warn("mqttMessage为空！"); //此处与MqttService中QOS设为非0（message.setQos(1)）无关
        //    } else if (mqttMessage.getPayload() == null) {
        //        log.warn("mqttMessage.getPayload()为空！");
        //    } else {
        //        strMessage = new String(mqttMessage.getPayload());
        //    }
        //} catch (MqttException e) {
        //    e.printStackTrace();
        //}

        //if (ArrayUtil.isNotEmpty(strArrayTopics)) {
        //    log.info("----Sent---->Topic: {}\tData: {}", strArrayTopics[0], strMessage);
        //}
    }

    public void setService(MqttService mqttService) {
        this.mqttService = mqttService;
    }
}
