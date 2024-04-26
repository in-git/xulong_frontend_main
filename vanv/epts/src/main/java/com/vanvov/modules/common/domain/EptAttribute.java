package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Optional;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 公共属性
 * @date 2023/3/2
 */

@Getter
@Setter
@ToString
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
    @JSONField(name = "wordWrap")
    @JsonProperty("wordWrap")
    private Boolean wordWrap;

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
     * 数值分割符
     */
    @JSONField(name = "format")
    @JsonProperty("format")
    private String format;

    /**
     * Arabic
     */
    @JSONField(name = "arabic")
    @JsonProperty("arabic")
    private String arabic;

    /**
     * 图片
     */
    @JSONField(name = "src")
    @JsonProperty("src")
    private String src;

    /**
     * 翻转角度
     */
    @JSONField(name = "rotate")
    @JsonProperty("rotate")
    private Integer rotate;

// fixme 以下兼容旧版属性

    @JSONField(name = "textDecoration")
    @JsonProperty("textDecoration")
    private String textDecoration;

    public String getDecoration() {
        return decoration == null ? textDecoration : decoration;
    }

    /**
     * 二维码
     */
    @JSONField(name = "qrConfig")
    @JsonProperty("qrConfig")
    private EptQrCode qrCode;
    /**
     * 条码
     */
    @JSONField(name = "barcodeConfig")
    @JsonProperty("barcodeConfig")
    private EptBarCode barCode;

    /**
     * 条码文本
     */
    @JSONField(name = "bartext")
    @JsonProperty("bartext")
    private String barText;

    @JSONField(name = "decimal")
    @JsonProperty("decimal")
    private EptProperties suffix;

    /**
     * @return 条码/二维码内容
     */
    public String getText() {
        if (StringUtils.isNotBlank(type)) {
            // 二维码
            if (type.contains("qrcode")) {
                return Optional.ofNullable(qrCode).map(EptQrCode::getContext).orElse(text);
            }
            // 条形码
            if (type.contains("barcode")) {
                return Optional.ofNullable(barCode).map(EptBarCode::getBarText).orElse(text);
            }
        }
        return text == null ? barText : text;
    }

    /**
     * @return 背景色
     */
    public String getBgColor() {
        if (StringUtils.isNotBlank(type)) {
            // 二维码
            if (type.contains("qrcode")) {
                return Optional.ofNullable(qrCode).map(EptQrCode::getBgColor).orElse(bgColor);
            }
            // 条形码
            if (type.contains("barcode")) {
                return Optional.ofNullable(barCode).map(EptBarCode::getBgColor).orElse(bgColor);
            }
        }
        return bgColor;
    }

    /**
     * 条码内容颜色
     */
    @JSONField(name = "lineColor")
    @JsonProperty("lineColor")
    private String lineColor;

    /**
     * @return 前景色
     */
    public String getTextColor() {
        if (StringUtils.isNotBlank(type)) {
            // 二维码
            if (type.contains("qrcode")) {
                return Optional.ofNullable(qrCode).map(EptQrCode::getFwColor).orElse(textColor);
            }
            // 条形码
            if (type.contains("barcode")) {
                return Optional.ofNullable(barCode).map(EptBarCode::getLineColor).orElse(textColor);
            }
        }
        return lineColor == null ? textColor : lineColor;
    }

    /**
     * 边长/大小
     */
    @JSONField(name = "size")
    @JsonProperty("size")
    private int size;

    public int getWidth() {
        if (StringUtils.isNotBlank(type)) {
            // 二维码
            if (type.contains("qrcode")) {
                return Optional.ofNullable(qrCode).map(EptQrCode::getSize).orElse(size);
            }
            // 条形码
            if (type.contains("barcode")) {
                return Optional.ofNullable(barCode).map(EptBarCode::getWidth).orElse(width);
            }
        }
        return width == 0 ? size : width;
    }

    public int getHeight() {
        if (StringUtils.isNotBlank(type)) {
            // 二维码
            if (type.contains("qrcode")) {
                return Optional.ofNullable(qrCode).map(EptQrCode::getSize).orElse(size);
            }
            // 条形码
            if (type.contains("barcode")) {
                return Optional.ofNullable(barCode).map(EptBarCode::getHeight).orElse(height);
            }
        }
        return height == 0 ? size : height;
    }
}