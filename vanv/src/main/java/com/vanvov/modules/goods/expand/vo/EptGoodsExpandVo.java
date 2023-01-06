package com.vanvov.modules.goods.expand.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.v2.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.v2.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * @author vanv
 * @version 1.0
 * @description 商品扩展属性视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
@Data
@ApiModel("商品扩展属性视图对象")
public class EptGoodsExpandVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelIgnore
    @ApiModelProperty("主键")
    private Long expandId;

    /**
     * 商品Id
     */
    @ApiModelProperty("商品Id")
    @FieldExecuteAttr
    @ExcelProperty("商品Id")
    private Long goodsId;

    /**
     * 商品字段Id
     */
    @ApiModelProperty("商品字段Id")
    @FieldExecuteAttr
    @ExcelProperty("商品字段Id")
    private Long fieldId;

    /**
     * 扩展字段值
     */
    @ApiModelProperty("扩展字段值")
    @FieldExecuteAttr
    @ExcelProperty("扩展字段值")
    private String value;

    /**
     * 扩展字段Code
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ApiModelProperty("扩展字段Code")
    @ExcelProperty("扩展字段Code")
    private String fieldCode;
    /**
     * 扩展字段名称
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ApiModelProperty("扩展字段名称")
    @ExcelProperty("扩展字段名称")
    private String fieldName;
    /**
     * 扩展字段状态
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ApiModelProperty("扩展字段状态")
    @ExcelProperty("扩展字段状态")
    private String status;
}
