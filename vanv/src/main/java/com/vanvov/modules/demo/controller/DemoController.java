package com.vanvov.modules.demo.controller;

import cn.hutool.core.date.DateUtil;
import com.vanvov.modules.v2.common.mqtt.service.SendServiceImpl;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 9:58
 * @description:
 */
@Deprecated
@RestController
@RequestMapping("/demo")
public class DemoController {
    @Autowired
    private MqttService mqttService;
    @Autowired
    private ScheduledExecutorService executorService;

    @GetMapping
    public String send() {

        // 开启3个线程
        for (int i = 0; i < 3; i++) {

            executorService.schedule(() -> {

                String id = String.valueOf(SendServiceImpl.snowId());

                //mqttService.send("/epts/s2c/abc", id);

            }, 10, TimeUnit.MILLISECONDS);
        }

        return "Success On " + DateUtil.now();
    }
}