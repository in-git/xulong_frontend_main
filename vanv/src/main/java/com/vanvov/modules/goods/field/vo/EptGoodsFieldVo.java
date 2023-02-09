package com.vanvov.modules.goods.field.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.v2.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.v2.common.vo.PramsVo;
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
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
@Data
@ApiModel("商品字段视图对象")
public class EptGoodsFieldVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelIgnore
    @ApiModelProperty("Id")
    private Long fieldId;

    /**
     * 字段code
     */
    @Pattern(regexp = "^[a-zA-Z]\\w+", message = "fieldCode need start with character and support number. (eg: username88)")
    @ApiModelProperty("字段code")
    @FieldExecuteAttr
    @ExcelProperty("字段code")
    private String fieldCode;

    /**
     * 字段名
     */
    @ApiModelProperty("字段名")
    @FieldExecuteAttr
    @ExcelProperty("字段名")
    private String fieldName;

    /**
     * 帐号状态（0正常 1停用）
     */
    @ApiModelProperty("帐号状态（0正常 1停用）")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("帐号状态（0正常 1停用）")
    private String status;

    /**
     * 可删除（N代表不可删 Y代表可删）
     */
    @ApiModelProperty("可删除（N代表不可删 Y代表可删）")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("可删除（N代表不可删 Y代表可删）")
    private String isDel;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @FieldExecuteAttr
    @ExcelProperty("备注")
    private String remark;

}
