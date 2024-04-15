package com.vanvov.modules.common.mqtt.topic.hardware;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/19
 */
@Getter
@Setter
@ToString
public class PriceTagRef extends PriceTagCode {
    /**
     * 执行流水号
     */
    private int packetSn;
    /**
     * 原基站编码
     */
    private String num;
    /**
     * 队列ID
     */
    private String queueId;

    public PriceTagRef(String tagCode, int packetSn, String num) {
        super(tagCode);
        this.packetSn = packetSn;
        this.num = num;
    }
}
