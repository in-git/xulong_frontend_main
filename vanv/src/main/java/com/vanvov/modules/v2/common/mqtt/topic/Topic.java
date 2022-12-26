package com.vanvov.modules.v2.common.mqtt.topic;

import java.io.Serializable;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 20:41
 * @description: 消息主题公共部分
 */
public abstract class Topic implements Serializable {
    /**
     * 操作类型
     */
    private String action;
    /**
     * 基站编号
     */
    private String stationNum;

    public void setAction(String action) {
        this.action = action;
    }

    public String getAction() {
        return action;
    }

    public String getStationNum() {
        return stationNum;
    }

    public void setStationNum(String stationNum) {
        this.stationNum = stationNum;
    }

    /**
     * @return mqtt接口地址
     */
    public abstract String sendAddr();

    @Override
    public String toString() {
        return "Topic{" +
                "action='" + action + '\'' +
                ", stationNum='" + stationNum + '\'' +
                '}';
    }
}
