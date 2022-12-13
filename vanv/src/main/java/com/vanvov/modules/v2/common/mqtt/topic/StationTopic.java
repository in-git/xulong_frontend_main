package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 20:37
 * @description: 基站信息上报
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class StationTopic extends Topic {

    /**
     * 基站IP
     */
    private String stationIp;
    /**
     * 基站物理地址
     */
    private String mac;

    @Override
    public String getAction() {
        return "stationInfo";
    }

    @Override
    public String sendAddr() {
        return "/epts/c2s/station/" + getStationNum() + "/info";
    }

    @Override
    public String toString() {
        return super.toString() + "StationEscalation{" +
                "stationIp='" + stationIp + '\'' +
                ", mac='" + mac + '\'' +
                '}';
    }
}
