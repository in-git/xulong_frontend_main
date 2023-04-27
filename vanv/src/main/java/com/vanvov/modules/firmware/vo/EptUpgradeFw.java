package com.vanvov.modules.firmware.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/4/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptUpgradeFw {
    /**
     * 固件尺寸
     */
    private String resolutionId;
    /**
     * 固件版本号
     */
    private String version;
}
