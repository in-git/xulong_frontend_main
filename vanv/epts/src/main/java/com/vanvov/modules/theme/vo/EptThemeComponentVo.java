package com.vanvov.modules.theme.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.EasyRewrite;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 主题组件视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("主题组件视图对象")
public class EptThemeComponentVo extends PramsVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @JSONField(name = "templateId")
    @JsonProperty("templateId")
    @ExcelIgnore
    private Long componentId;

    /**
     * 组件名称
     */
    @JSONField(name = "templateName")
    @JsonProperty("templateName")
    @FieldExecuteAttr
    @ExcelProperty("组件名称")
    private String componentName;

    /**
     * 组件内容
     */
    @JSONField(name = "templateData")
    @JsonProperty("templateData")
    @FieldExecuteAttr
    @ExcelProperty("组件内容")
    private String components;

    /**
     * 宽度
     */
    @FieldExecuteAttr(required = "size.width")
    @ExcelProperty("宽度")
    private Integer width;

    /**
     * 高度
     */
    @FieldExecuteAttr(required = "size.height")
    @ExcelProperty("高度")
    private Integer height;

    /**
     * 缩放比例
     */
    @ExcelIgnore
    private Float scale;

    /**
     * 组件(URL)
     */
    @ResourceURL
    @FieldExecuteAttr
    @ExcelProperty("组件(URL)")
    private String imgSrc;

    /**
     * 标识（0主体 1关联）
     */
    @ExcelProperty
    @I18n("poi.head.goods.major")
    @EasyRewrite(value = "major")
    private String major;

    /**
     * 关联模版
     */
    @JSONField(name = "templateList")
    @JsonProperty("templateList")
    private JSONArray ref;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;
}
