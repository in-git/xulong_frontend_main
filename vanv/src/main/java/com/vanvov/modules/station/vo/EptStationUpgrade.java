package com.vanvov.modules.station.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/1
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptStationUpgrade {
    /**
     * 基站编号
     */
    private Long id;
    /**
     * 升级类型[0-2]
     */
    private String type;
    /**
     * 固件URL
     */
    private String uri;
}