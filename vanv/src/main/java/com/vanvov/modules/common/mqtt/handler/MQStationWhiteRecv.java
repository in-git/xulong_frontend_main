package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.common.mqtt.domain.MQWhiteRecv;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/26
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("taskListRec")
public class MQStationWhiteRecv implements MqttMessageHandler {
    private final RedisCacheService redisCacheService;

    @Override
    public void process(JSONObject jo) {
        log.info("recv  {}", jo);
        MQWhiteRecv recv = jo.toJavaObject(MQWhiteRecv.class);

        //TODO 唤醒失败,切换基站
        if (recv.getRecListLen() == 0) {
            return;
        }

        // 价签已唤醒,推送下发数据
        String name = recv.getStationNum();
        redisCacheService.publish(name, Constants.SEND_QUEUE_NOTIFY, null);
    }
}