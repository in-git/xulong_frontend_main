package com.vanvov.mqtt.service;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @description: 消息处理工厂
 * @author: Mao
 * @create: 2021-10-09 16:39
 */
@Component
public class MqttMessageHandlerFactory implements ApplicationContextAware {

    private static Map<String, MqttMessageHandler> map;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        map = applicationContext.getBeansOfType(MqttMessageHandler.class);
    }

    public static MqttMessageHandler getHandler(String action) {
        return map.get(action);
    }
}
