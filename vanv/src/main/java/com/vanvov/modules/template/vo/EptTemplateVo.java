package com.vanvov.modules.template.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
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
 * @description 模版视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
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
     * 模板代码
     */
    @ApiModelProperty("模板代码")
    @FieldExecuteAttr
    @ExcelProperty("模板代码")
    private String templateCode;

    /**
     * 自动编号
     */
    @ApiModelProperty("自动编号")
    @FieldExecuteAttr(required = "自动编号不能为空")
    @ExcelProperty("自动编号")
    private Integer autoNum;

    /**
     * 模板名称
     */
    @ApiModelProperty("模板名称")
    @FieldExecuteAttr(required = "模板名称不能为空")
    @ExcelProperty("模板名称")
    private String templateName;

    /**
     * 价签分辨率
     */
    @ApiModelProperty("价签分辨率")
    @FieldExecuteAttr(required = "价签分辨率不能为空")
    @ExcelProperty("价签分辨率")
    private Long templateResolution;

    /**
     * 价签颜色
     */
    @ApiModelProperty("价签颜色")
    @FieldExecuteAttr(required = "价签颜色不能为空")
    @ExcelProperty("价签颜色")
    private String templateColor;

    /**
     * 模板状态（0：未绘制，1：已绘制）
     */
    @ApiModelProperty("模板状态（0：未绘制，1：已绘制）")
    @FieldExecuteAttr
    @ExcelProperty("模板状态（0：未绘制，1：已绘制）")
    private String templateStatus;

    /**
     * 模版JSON数据
     */
    @ApiModelProperty("模版JSON数据")
    @FieldExecuteAttr
    private String templateData;

    /**
     * 模板预览图(base64)
     */
    @ApiModelProperty("模板预览图(base64)")
    @FieldExecuteAttr
    @ExcelProperty("模板预览图(base64)")
    private String preview;

    /**
     * 缩放比例
     */
    @ApiModelProperty("缩放比例")
    @FieldExecuteAttr
    @ExcelProperty("缩放比例")
    private Float scale;


    @ApiModelProperty("模板图片地址")
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String imgSrc;

    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    @JsonIgnore
    private EptResolutionVo resolution;

    @ApiModelProperty("模板使用数")
    @ExcelProperty("模板使用数")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer useNum;

    // 以下为兼容旧数据格式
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
