package com.vanvov.modules.resolution.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;


/**
 * @author vanv
 * @version 1.0
 * @description 尺寸视图对象
 * @date 2022-12-29
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("尺寸视图对象")
public class EptResolutionVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelIgnore
    @ApiModelProperty("主键")
    private Long resolutionId;

    /**
     * 宽度
     */
    @ApiModelProperty("宽度")
    @FieldExecuteAttr(required = "width not be null")
    @ExcelProperty("宽度")
    private Integer width;

    /**
     * 高度
     */
    @ApiModelProperty("高度")
    @FieldExecuteAttr(required = "height not be null")
    @ExcelProperty("高度")
    private Integer height;

    /**
     * 型号编码
     */
    @ApiModelProperty("型号代码")
    @ExcelProperty("型号代码")
    private String code;

    /**
     * 颜色
     */
    @ApiModelProperty("颜色")
    @ExcelProperty("颜色")
    private String color;

    /**
     * 尺寸描述
     */
    @Pattern(regexp = "^(\\d+.)?\\d+[^.]*$", message = "Description incorrect format! it need start with number. (eg: 2.9寸)")
    @ApiModelProperty("尺寸描述")
    @FieldExecuteAttr
    @ExcelProperty("尺寸描述")
    private String description;

    /**
     * 尺寸DPI
     */
    @ApiModelProperty("DPI")
    @FieldExecuteAttr
    @ExcelProperty("DPI")
    private Integer dpi;

    /**
     * 颜色模式 (0：单色 1：全彩)
     */
    @ApiModelProperty("颜色模式")
    @FieldExecuteAttr
    @ExcelProperty("颜色模式")
    private String mode;

    /**
     * 缩放尺寸
     */
    @ApiModelProperty("缩放尺寸")
    @FieldExecuteAttr(required = "scale not be null")
    @ExcelProperty("缩放尺寸")
    @ContentStyle(dataFormat = 2)
    private BigDecimal scale;

    /**
     * 是否需要翻转（0：无须；1：需要）
     */
    @ApiModelProperty("是否需要翻转（0：无须；1：需要）")
    @FieldExecuteAttr(required = "rotate not be null")
    @ExcelProperty("是否需要翻转（0：无须；1：需要）")
    @ColumnWidth(20)
    private Integer toRotate;
}
