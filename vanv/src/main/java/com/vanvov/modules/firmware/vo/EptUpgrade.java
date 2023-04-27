package com.vanvov.modules.firmware.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 固件升级
 * @date 2023/2/8
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptUpgrade {
    @NotNull(message = "upgrade list not be null")
    private List<Long> tags;

    private EptUpgradeFw firmware;

}
