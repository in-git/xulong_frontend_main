package com.vanvov.modules.common.mqtt.domain;

import lombok.*;

import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站连接后按间隔 10s 周期上报
 * @date 2022/12/15
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Setter
@Getter
@ToString
public class MQStationInfo extends MQBody {
    /**
     * 基站 IP
     */
    private String stationIp;
    /**
     * Mac 地址
     */
    private String mac;
    /**
     * 时间
     */
    private Date time;
    /**
     * 固件版本
     */
    private String version;
    /**
     * 多基站序号
     */
    private Byte apSn;
}