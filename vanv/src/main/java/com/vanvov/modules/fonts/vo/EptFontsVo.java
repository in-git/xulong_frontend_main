package com.vanvov.modules.fonts.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 字体视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("字体视图对象")
public class EptFontsVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @FieldExecuteAttr(required = "fonts.name.empty")
    @ExcelProperty("名称")
    private String name;

    /**
     * 路径
     */
    @ApiModelProperty("路径")
    @ResourceURL
    @FieldExecuteAttr
    @ExcelProperty("路径")
    private String path;

    /**
     * 状态(0有效 1无效)
     */
    @ApiModelProperty("状态(0有效 1无效)")
    @FieldExecuteAttr
    @ExcelProperty("状态(0有效 1无效)")
    private String status;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @FieldExecuteAttr(required = "sunlux.dept.id.empty")
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

}
