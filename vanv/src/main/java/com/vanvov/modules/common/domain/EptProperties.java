package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 属性额外配置
 * @date 2023/9/27
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EptProperties {
    /**
     * superscript：上标  subscript：下标
     */
    private String align;
    /**
     * 颜色
     */
    private String color;
    /**
     * 大小
     */
    private float fontSize;
    /**
     * 移除小数点
     */
    private boolean includeDecimal;

    @Deprecated
    public float getFontSize() {
        return fontSize > 1 ? 0.5f : fontSize;
    }
}