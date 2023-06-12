package com.vanvov.modules.common.mqtt.topic;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站信息上报
 * @date 2023/6/12
 */
public class NoticeGwPush extends Topic {
    public NoticeGwPush() {
        super("GwApInfo");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/GwAp/info";
    }
}