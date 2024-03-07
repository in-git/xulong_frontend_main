package com.vanvov.modules.priceTag.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/30
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptTagLight {
    /**
     * 颜色
     */
    private int color;
    /**
     * 次数
     */
    private int times;
    /**
     * 价签编码
     */
    private String[] tags;
}
