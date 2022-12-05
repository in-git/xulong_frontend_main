package com.vanvov.modules.demo.controller;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 9:58
 * @description:
 */
@RestController
@RequestMapping("/demo")
public class DemoController {
    @Autowired
    private MqttService mqttService;

    @GetMapping
    public String send() {
        for (int i = 0; i < 100; i++) {

            JSONObject object = new JSONObject();
            object.put("TEST", "测试数据" + i);
            mqttService.send("testtopic/" + i, object.toJSONString());
        }

        return "Success";
    }

}
