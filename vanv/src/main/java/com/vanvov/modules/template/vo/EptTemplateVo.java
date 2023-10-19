package com.vanvov.modules.template.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;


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
    @ExcelProperty
    @I18n("poi.head.template.name")
    @ColumnWidth(25)
    private String templateName;

    /**
     * 价签分辨率
     */
    @ApiModelProperty("价签分辨率")
    @FieldExecuteAttr(required = "template.data.input.size.empty")
    @ExcelIgnore
    private Long resolutionId;

    /**
     * 颜色
     */
    @ApiModelProperty("颜色")
    @FieldExecuteAttr(required = "template.data.input.color.empty")
    @ExcelProperty
    @I18n("poi.head.color")
    private String templateColor;

    /**
     * 模版JSON数据
     */
    @ExcelIgnore
    @ApiModelProperty("模版JSON数据")
    private String templateData;

    /**
     * 模板图片地址
     */
    @ApiModelProperty("模板图片地址")
    @ResourceURL
    @ExcelProperty
    @I18n("poi.head.preview.uri")
    @ColumnWidth(80)
    private String imgSrc;

    /**
     * 缩放比例
     */
    @ApiModelProperty("缩放比例")
    @ExcelIgnore
    private Float scale;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TimeZone
    @FieldExecuteAttr(value = 3)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.create.time")
    @ColumnWidth(25)
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TimeZone
    @FieldExecuteAttr(value = 3)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.update.time")
    @ColumnWidth(25)
    private Date updateTime;


    @ExcelProperty
    @I18n("poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    private EptResolutionVo resolution;

    @ApiModelProperty("模板的描述")
    @ExcelProperty
    @I18n("poi.head.size")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ApiModelProperty("模板的宽度")
    @ExcelProperty
    @I18n("poi.head.template.width")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

    @ApiModelProperty("模板的高度")
    @ExcelProperty
    @I18n("poi.head.template.height")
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