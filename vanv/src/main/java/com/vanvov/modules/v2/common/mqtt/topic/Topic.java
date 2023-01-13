package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 20:41
 * @description: 消息主题公共部分
 */
public abstract class Topic implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 操作标识
     */
    @Getter
    @Setter
    protected String action;
    /**
     * 基站编号
     */
    @Getter
    @Setter
    protected String stationNum;

    protected Topic(String action) {
        this.action = action;
    }

    /**
     * @return mqtt接口地址
     */
    public abstract String sendAddr();
}
