package com.vanvov.modules.device.vo;

import com.vanvov.modules.common.domain.EptThemeAssembly;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/6/19
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptBoundThemeVo {
    /**
     * 设备ID
     */
    private String mediaId;

    /**
     * 主题ID
     */
    private Long themeId;

    /**
     * 组件
     */
    private List<EptThemeAssembly> components;
}
