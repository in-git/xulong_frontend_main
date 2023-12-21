package com.vanvov.modules.priceTag.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/21
 */
@Getter
@Setter
@NoArgsConstructor
public class EptTagRefGoods {
    /**
     * 分屏别名
     */
    private String label;
    /**
     * 绑定商品ID
     */
    private Long value;
}
