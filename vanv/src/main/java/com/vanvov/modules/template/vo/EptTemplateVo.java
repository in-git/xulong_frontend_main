package com.vanvov.modules.template.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * @author vanv
 * @version 1.0
 * @description 模版视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("模版视图对象")
public class EptTemplateVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelIgnore
    @ApiModelProperty("主键")
    private Long templateId;

    /**
     * 模板名称
     */
    @ApiModelProperty("模板名称")
    @FieldExecuteAttr(required = "template.data.input.name.empty")
    @ExcelProperty("模板名称")
    private String templateName;

    /**
     * 价签分辨率
     */
    @ApiModelProperty("价签分辨率")
    @FieldExecuteAttr(required = "template.data.input.size.empty")
    @ExcelProperty(value = "价签分辨率", converter = CustomLongConverter.class)
    private Long resolutionId;

    /**
     * 价签颜色
     */
    @ApiModelProperty("价签颜色")
    @FieldExecuteAttr(required = "template.data.input.color.empty")
    @ExcelProperty("价签颜色")
    private String templateColor;

    /**
     * 模版JSON数据
     */
    @ExcelIgnore
    @ApiModelProperty("模版JSON数据")
    @FieldExecuteAttr
    private String templateData;

    /**
     * 模板图片地址
     */
    @ApiModelProperty("模板图片地址")
    @ResourceURL
    @FieldExecuteAttr
    @ExcelProperty("模板图片地址")
    @ColumnWidth(40)
    private String imgSrc;

    /**
     * 缩放比例
     */
    @ApiModelProperty("缩放比例")
    @FieldExecuteAttr
    @ExcelProperty("缩放比例")
    private Float scale;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    private EptResolutionVo resolution;

    @ApiModelProperty("模板的描述")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ApiModelProperty("模板的宽度")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

    @ApiModelProperty("模板的高度")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionHeight;

    public String getResolutionDesc() {
        return resolution == null ? null : resolution.getDescription();
    }

    public int getResolutionWidth() {
        return resolution == null ? 0 : resolution.getWidth();
    }

    public int getResolutionHeight() {
        return resolution == null ? 0 : resolution.getHeight();
    }
}
