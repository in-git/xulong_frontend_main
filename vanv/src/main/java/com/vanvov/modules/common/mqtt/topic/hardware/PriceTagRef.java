package com.vanvov.modules.common.mqtt.topic.hardware;

import lombok.Getter;
import lombok.Setter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/19
 */
@Getter
@Setter
public class PriceTagRef extends PriceTagCode {
    /**
     * 执行流水号
     */
    private int packetSn;
    /**
     * 原基站编码
     */
    private String origStationNum;

    public PriceTagRef(String tagCode, int packetSn, String origStationNum) {
        super(tagCode);
        this.packetSn = packetSn;
        this.origStationNum = origStationNum;
    }
}
