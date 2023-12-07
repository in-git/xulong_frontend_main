package com.vanvov.modules.goods.field.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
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
    private Long fieldId;

    /**
     * 字段code
     */
    @Pattern(regexp = "^[a-zA-Z]\\w+", message = "goods.field.input.format")
    private String fieldCode;

    /**
     * 字段名
     */
    private String fieldName;

    /**
     * 类型（0文本 1数值 2图片）
     */
    private String fieldType;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 类型（0私有 1共享）
     */
    private String share;

    /**
     * 可删除（N代表不可删 Y代表可删）
     */
    @FieldExecuteAttr(value = 1)
    private String isDel;

    /**
     * 备注
     */
    private String remark;

    /**
     * 禁止编辑
     */
    @Disable
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean disable;

    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;
}