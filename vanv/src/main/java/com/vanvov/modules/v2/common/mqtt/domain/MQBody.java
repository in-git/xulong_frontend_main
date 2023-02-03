package com.vanvov.modules.v2.common.mqtt.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/15
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public abstract class MQBody implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 操作类型
     */
    private String action;
    /**
     * 基站编号
     */
    private String stationNum;
}
