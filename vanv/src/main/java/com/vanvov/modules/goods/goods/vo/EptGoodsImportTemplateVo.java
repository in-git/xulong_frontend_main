package com.vanvov.modules.goods.goods.vo;

import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;


/**
 * 商品信息视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@ApiModel("商品信息视图对象")
public class EptGoodsImportTemplateVo {
    private static final long serialVersionUID = 1L;
    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ApiModelProperty("商品名称")
    private String goodsName;
    /**
     * 条形码
     */
    @Excel(name = "条形码")
    @ApiModelProperty("条形码")
    private String barCode;
    /**
     * 计价单位
     */
    @Excel(name = "计价单位")
    @ApiModelProperty("计价单位")
    private String salesUnit;
    /**
     * 零售价
     */
    @Excel(name = "零售价")
    @ApiModelProperty("零售价")
    private BigDecimal retailPrice;
    /**
     * 会员价
     */
    @Excel(name = "会员价")
    @ApiModelProperty("会员价")
    private BigDecimal memberPrice;
    /**
     * 促销价
     */
    @Excel(name = "促销价")
    @ApiModelProperty("促销价")
    private BigDecimal salePrice;
    /**
     * 二维码URL
     */
    @Excel(name = "二维码URL")
    @ApiModelProperty("二维码URL")
    private String qrcodeUrl;
    /**
     * 扩展字段
     */
    private Map<String, String> expands;
}
