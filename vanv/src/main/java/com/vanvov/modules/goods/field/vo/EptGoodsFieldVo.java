package com.vanvov.modules.goods.field.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;


/**
 * @author vanv
 * @version 1.0
 * @description 商品字段视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("商品字段视图对象")
public class EptGoodsFieldVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ApiModelProperty("Id")
    private Long fieldId;

    /**
     * 字段code
     */
    @Pattern(regexp = "^[a-zA-Z]\\w+", message = "goods.field.input.format")
    @ApiModelProperty("字段code")
    @FieldExecuteAttr
    private String fieldCode;

    /**
     * 字段名
     */
    @ApiModelProperty("字段名")
    @FieldExecuteAttr
    private String fieldName;

    /**
     * 类型（0文本 1数值 2图片）
     */
    @JSONField(name = "fieldType")
    @JsonProperty("fieldType")
    @ApiModelProperty("类型（0文本 1数值 2图片）")
    @FieldExecuteAttr
    private String type;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("使用状态（0正常 1停用）")
    @FieldExecuteAttr
    private String status;

    /**
     * 可删除（N代表不可删 Y代表可删）
     */
    @ApiModelProperty("可删除（N代表不可删 Y代表可删）")
    @FieldExecuteAttr(value = 1)
    private String isDel;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @FieldExecuteAttr
    private String remark;

    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;
}