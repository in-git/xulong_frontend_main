package com.vanvov.modules.goods.goods.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


/**
 * @author vanv
 * @version 1.0
 * @description 商品视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("商品视图对象")
public class EptGoodsVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品Id
     */
    @ExcelIgnore
    @ApiModelProperty("商品Id")
    private Long goodsId;

    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    @FieldExecuteAttr
    @ExcelProperty("商品名称")
    private String goodsName;

    /**
     * 条形码
     */
    @Pattern(regexp = "^\\d{0,32}", message = "goods.input.barcode.regex")
    @ApiModelProperty("条形码")
    @FieldExecuteAttr
    @ExcelProperty("条形码")
    private String barCode;

    /**
     * 计价单位
     */
    @ApiModelProperty("计价单位")
    @FieldExecuteAttr
    @ExcelProperty("计价单位")
    private String salesUnit;

    /**
     * 零售价
     */
    @ApiModelProperty("零售价")
    @FieldExecuteAttr
    @ExcelProperty("零售价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @ApiModelProperty("会员价")
    @FieldExecuteAttr
    @ExcelProperty("会员价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @ApiModelProperty("促销价")
    @FieldExecuteAttr
    @ExcelProperty("促销价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal salePrice;

    /**
     * 二维码URL
     */
    @ApiModelProperty("二维码")
    @FieldExecuteAttr
    @ExcelProperty("二维码")
    @ColumnWidth(25)
    private String qrcodeUrl;

    /**
     * 刷新次数
     */
    @ApiModelProperty("刷新次数")
    @FieldExecuteAttr
    @ExcelProperty("刷新次数")
    private Long refreshTimes;

    /**
     * 商品图片(多张用分号隔开)
     */
    @ApiModelProperty("商品图片(多张用分号隔开)")
    @ResourceURL
    @FieldExecuteAttr
    @ExcelProperty("商品图片")
    @ColumnWidth(40)
    private String goodsPhoto;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "创建时间", converter = CustomDateConverter.class)
    private Date createTime;


    @ApiModelProperty("商品属性")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_WRITE)
    private List<EptGoodsExpandVo> expands;

    @ApiModelProperty("第三方商品扩展属性")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String extendParams;

}