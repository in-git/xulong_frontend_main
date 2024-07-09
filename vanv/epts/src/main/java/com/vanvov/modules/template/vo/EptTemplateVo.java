package com.vanvov.modules.template.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.*;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import io.swagger.annotations.ApiModel;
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
    private Long templateId;

    /**
     * 模板名称
     */
    @FieldExecuteAttr(required = "template.data.input.name.empty")
    @ExcelProperty
    @I18n("poi.head.template.name")
    @ColumnWidth(25)
    private String templateName;

    /**
     * 价签分辨率
     */
    @FieldExecuteAttr(required = "template.data.input.size.empty")
    @ExcelIgnore
    private Long resolutionId;

    /**
     * 颜色
     */
    @FieldExecuteAttr(required = "template.data.input.color.empty")
    @ExcelProperty
    @I18n("poi.head.color")
    @EasyRewrite(value = "color")
    private String templateColor;

    /**
     * 模版JSON数据
     */
    @FieldExecuteAttr(1)
    @ExcelIgnore
    private String templateData;

    /**
     * 模板图片地址
     */
    @FieldExecuteAttr(1)
    @ResourceURL
    @ExcelProperty
    @I18n("poi.head.preview.uri")
    @ColumnWidth(80)
    private String imgSrc;

    /**
     * 类型（0私有 1共享）
     */
    @ExcelProperty
    @I18n("poi.head.goods.share")
    @EasyRewrite(value = "share")
    private String share;

    /**
     * 标识（0主体 1关联）
     */
    @ExcelProperty
    @I18n("poi.head.goods.major")
    @EasyRewrite(value = "major")
    private String major;

    /**
     * 分屏标识（0单屏 1横向 2纵向）
     */
    @ExcelIgnore
    private String split;

    /**
     * 分屏别名
     */
    @ExcelIgnore
    private String alias;

    /**
     * 关联模版
     */
    @JSONField(name = "templateList")
    @JsonProperty("templateList")
    private JSONArray ref;

    /**
     * 缩放比例
     */
    @ExcelIgnore
    private Float scale;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    /**
     * 模式 (false: ESL true: LCD)
     */
    private boolean lcd;


    /**
     * 创建时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 3)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.create.time")
    @ColumnWidth(25)
    private Date createTime;

    /**
     * 更新时间
     */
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

    /**
     * 禁止编辑
     */
    @Disable
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean disable;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private JSONArray goodsList;

    @ExcelIgnore
    private EptResolutionVo resolution;

    @ExcelProperty
    @I18n("poi.head.size")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ExcelProperty
    @I18n("poi.head.template.width")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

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

    @Deprecated
    public String getTemplateColor() {
        if ("黑白".equals(templateColor)) {
            return "0";
        }
        if ("黑白红".equals(templateColor)) {
            return "1";
        }
        if ("黑白黄".equals(templateColor)) {
            return "2";
        }
        if ("黑白红黄".equals(templateColor)) {
            return "3";
        }
        return templateColor;
    }

    public JSONArray getGoodsList() {
        JSONArray refList = new JSONArray();
        if (alias == null || alias.isEmpty()) {
            JSONObject ref = new JSONObject();
            ref.put("label", "a");
            ref.put("value", null);
            refList.add(ref);
        } else {
            for (String string : alias.split(",")) {
                JSONObject ref = new JSONObject();
                ref.put("label", string);
                ref.put("value", null);
                refList.add(ref);
            }
        }
        return refList;
    }
}