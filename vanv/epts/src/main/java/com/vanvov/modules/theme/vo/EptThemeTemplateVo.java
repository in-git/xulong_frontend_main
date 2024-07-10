package com.vanvov.modules.theme.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 主题模板视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("主题模板视图对象")
public class EptThemeTemplateVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelIgnore
    private Long themeId;

    /**
     * 模板名称
     */
    @FieldExecuteAttr
    @ExcelProperty("模板名称")
    private String themeName;

    /**
     * 缩放比例
     */
    @ExcelIgnore
    private Float scale;

    /**
     * 宽度
     */
    @FieldExecuteAttr
    @ExcelProperty("宽度")
    private Integer width;

    /**
     * 高度
     */
    @FieldExecuteAttr
    @ExcelProperty("高度")
    private Integer height;

    /**
     * 背景链接
     */
    @FieldExecuteAttr
    @ExcelProperty("背景链接")
    private String background;

    /**
     * 边框
     */
    @FieldExecuteAttr
    @ExcelProperty("边框")
    private String texture;

    /**
     * 视频
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String imgSrc;

    /**
     * 图片
     */
    private JSONArray image;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

}