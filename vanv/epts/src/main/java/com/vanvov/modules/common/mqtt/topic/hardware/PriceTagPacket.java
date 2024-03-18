package com.vanvov.modules.common.mqtt.topic.hardware;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/17
 */

@Getter
@Setter
@ToString
public class PriceTagPacket extends PriceTagCode {
    /**
     * 执行流水号
     */
    private int packetSn;
    /**
     * 队列ID
     */
    private String queueId;

    public PriceTagPacket(String tagCode, int packetSn) {
        super(tagCode);
        this.packetSn = packetSn;
    }
}
