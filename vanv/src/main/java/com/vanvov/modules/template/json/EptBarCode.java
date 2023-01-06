package com.vanvov.modules.template.json;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/14
 */
@NoArgsConstructor
@Data
public class EptBarCode {
    /**
     * 背景色
     */
    @JSONField(name = "bgcolor")
    @JsonProperty("bgcolor")
    private String bgColor;
    /**
     * 是否绘制文本
     */
    @JSONField(name = "showText")
    @JsonProperty("showText")
    private boolean showText;
    /**
     * 条码文本
     */
    @JSONField(name = "bartext")
    @JsonProperty("bartext")
    private String barText;
    /**
     * 前景色
     */
    @JSONField(name = "lineColor")
    @JsonProperty("lineColor")
    private String lineColor;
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
     * 边距/补白
     */
    @JSONField(name = "margin")
    @JsonProperty("margin")
    private int margin;
}
