package com.vanvov.modules.demo.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedList;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/30
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
public class DemoController {
    private final MqttService mqttService;

    /**
     * @param num 基站编号
     */

    @GetMapping("demo")
    public List<String> test(String num, int x, int y) {
        List<String> strings = new LinkedList<>();
        TagQueue topic;
        for (int i = x; i < y; i++) {
            String format = String.format("22072900203206%04d", i);
            topic = new TagQueue(format);
            topic.setQueueId(String.valueOf(StrUtils.snowId()));
            topic.setPacketSn(StrUtils.shortId());
            topic.setImageStr("http://192.168.0.166:9020/epts-api/profile/upload/tag/1620718171660992511_1.bmp#http://192.168.0.166:9020/epts-api/profile/upload/tag/1620718171660992511_2.bmp");
            topic.setStatus((byte) 0);
            topic.setStationNum(num);
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                strings.add(format);
            }
        }
        return strings;
    }
}
