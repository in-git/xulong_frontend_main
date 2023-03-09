package com.vanvov.modules.common.domain;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 公共属性
 * @date 2023/3/2
 */

@Getter
@Setter
@NoArgsConstructor
public final class EptAttribute implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 类型
     */
    @JSONField(name = "type")
    @JsonProperty("type")
    private String type;
    /**
     * 宽度
     */
    @JSONField(name = "w")
    @JsonProperty("w")
    private int width;
    /**
     * 高度
     */
    @JSONField(name = "h")
    @JsonProperty("h")
    private int height;

    /**
     * 横坐标
     */
    @JSONField(name = "x")
    @JsonProperty("x")
    private int x;
    /**
     * 纵坐标
     */
    @JSONField(name = "y")
    @JsonProperty("y")
    private int y;
    /**
     * 图层
     */
    @JSONField(name = "z")
    @JsonProperty("z")
    private int z;

    /**
     * 是否绘制
     */
    @JSONField(name = "show")
    @JsonProperty("show")
    private boolean show;

    /**
     * 保持原图
     */
    @JSONField(name = "keep")
    @JsonProperty("keep")
    private boolean keep;

    /**
     * 背景色
     */
    @JSONField(name = "bgcolor")
    @JsonProperty("bgcolor")
    private String bgColor;

    /**
     * 前景色
     */
    @JSONField(name = "textColor")
    @JsonProperty("textColor")
    private String textColor;

    /**
     * 内容
     */
    @JSONField(name = "text")
    @JsonProperty("text")
    private String text;
    /**
     * 字段属性Id
     */
    @JSONField(name = "fieldId")
    @JsonProperty("fieldId")
    private long fieldId;

    /**
     * 字段属性名
     */
    @JSONField(name = "fieldCode")
    @JsonProperty("fieldCode")
    private String fieldName;

    /**
     * 字段属性值
     */
    @JSONField(name = "fieldName")
    @JsonProperty("fieldName")
    private String fieldValue;

    /**
     * 字号大小
     */
    @JSONField(name = "fontSize")
    @JsonProperty("fontSize")
    private String fontSize;

    /**
     * 字体库
     */
    @JSONField(name = "fontFamily")
    @JsonProperty("fontFamily")
    private String fontFamily;

    /**
     * 字体样式
     */
    @JSONField(name = "fontStyle")
    @JsonProperty("fontStyle")
    private String fontStyle;

    /**
     * 定位方式 flex-[q|w|e|a|s|d|z|x|c]
     * 对应键盘键位，表示九宫格中所在的位置
     */
    @JSONField(name = "textPosition")
    @JsonProperty("textPosition")
    private String position;

    /**
     * 下划线/中划线 underline、line-through
     */
    @JSONField(name = "decoration")
    @JsonProperty("decoration")
    private String decoration;

    /**
     * 是否加粗
     */
    @JSONField(name = "bold")
    @JsonProperty("bold")
    private boolean bold;

    /**
     * 换行模式
     */
    @JSONField(name = "wrap")
    @JsonProperty("wrap")
    private String wrap;

    /**
     * 单词截断
     */
    @JSONField(name = "wordBreak")
    @JsonProperty("wordBreak")
    private boolean wordBreak;

    /**
     * 是否绘制边框
     */
    @JSONField(name = "hasBorder")
    @JsonProperty("hasBorder")
    private boolean hasBorder;

    /**
     * 边框样式
     */
    @JSONField(name = "borderStyle")
    @JsonProperty("borderStyle")
    private String borderStyle;

    /**
     * 边框颜色
     */
    @JSONField(name = "borderColor")
    @JsonProperty("borderColor")
    private String borderColor;

    /**
     * 边距/补白
     */
    @JSONField(name = "margin")
    @JsonProperty("margin")
    private int margin;

    /**
     * 图片
     */
    @JSONField(name = "src")
    @JsonProperty("src")
    private String img;
}