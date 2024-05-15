package com.vanvov.modules.firmware.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 固件升级
 * @date 2023/2/8
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptUpgrade<T> {
    @NotNull(message = "firmware.upgrade.list.empty")
    private Set<T> tags;

    private EptUpgradeFw firmware;

}
