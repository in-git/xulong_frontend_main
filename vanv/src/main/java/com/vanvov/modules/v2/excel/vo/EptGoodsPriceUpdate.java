package com.vanvov.modules.v2.excel.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author: HuangYongLang
 * @Date: 2022/12/25
 * @Description:
 * @Version: 1.0
 */
@Getter
@Setter
public class EptGoodsPriceUpdate implements Serializable {
    private final static long serialVersionUID = 1L;
    /**
     * 条形码
     */
    @ExcelProperty("条形码")
    private String barCode;
    /**
     * 零售价
     */
    @ExcelProperty("零售价")
    private BigDecimal retailPrice;
    /**
     * 会员价
     */
    @ExcelProperty("会员价")
    private BigDecimal memberPrice;
    /**
     * 促销价
     */
    @ExcelProperty("促销价")
    private BigDecimal salePrice;
}
