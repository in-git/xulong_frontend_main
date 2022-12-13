package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 22:35
 * @description: 网关对价签刷新任务收到回复
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GatewayTopic extends Topic {
    /**
     * 下发队列id 执行完后回传
     */
    private String queueId;
    /**
     * 任务执行流水号标识
     */
    private String packetSn;

    @Override
    public String getAction() {
        return "etpUpdateReceived";
    }

    @Override
    public String sendAddr() {
        return "/epts/c2s/priceTag/update/received";
    }

    @Override
    public String toString() {
        return super.toString() + "GatewayTopic{" +
                "queueId=" + queueId +
                ", packetSn=" + packetSn +
                '}';
    }
}
