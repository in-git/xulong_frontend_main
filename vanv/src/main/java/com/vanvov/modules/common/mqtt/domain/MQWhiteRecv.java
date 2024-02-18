package com.vanvov.modules.common.mqtt.domain;

import lombok.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/26
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Setter
@Getter
@ToString
public class MQWhiteRecv extends MQBody {
    /**
     * 已接收到的任务名单长度
     */
    private int recListLen;

    /**
     * 执行流水号
     */
    private Integer packetSn;
}
