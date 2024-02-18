package com.vanvov.modules.sendqueue.redis;

import com.vanvov.common.constant.Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/17
 */
@Configuration
public class RedisMessageConfig {
    /**
     * 消息监听器适配器
     */
    @Bean
    public MessageListenerAdapter listenerAdapter(RedisMessageListener receiver) {
        //这个地方是给 messageListenerAdapter 传入一个消息接受的处理器，利用反射的方法调用“onMessage”
        return new MessageListenerAdapter(receiver, "onMessage");
    }

    /**
     * redis消息监听器容器
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory, MessageListenerAdapter listenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        // 订阅 stash
        container.addMessageListener(listenerAdapter, new PatternTopic(Constants.STASH_QUEUE_NOTIFY));
        // 订阅 send
        container.addMessageListener(listenerAdapter, new PatternTopic(Constants.SEND_QUEUE_NOTIFY));
        // 这个container 可以添加多个 messageListener
        return container;
    }
}