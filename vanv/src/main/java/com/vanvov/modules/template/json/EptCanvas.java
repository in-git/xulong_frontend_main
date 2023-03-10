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
public class EptCanvas {
    /**
     * 模板id(不存在时为空)
     */
    @JSONField(name = "id")
    @JsonProperty("id")
    private Long id;

    /**
     * 模板名称
     */
    @JSONField(name = "name")
    @JsonProperty("name")
    private String name;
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
     * 缩放
     */
    @JSONField(name = "scale")
    @JsonProperty("scale")
    private float scale;

    /**
     * 预览图
     */
    @JSONField(name = "imgSrc")
    @JsonProperty("imgSrc")
    private String src;

    /**
     * 尺寸id
     */
    @JSONField(name = "templateResolution")
    @JsonProperty("templateResolution")
    private String resolutionId;
    /**
     * 设备颜色
     */
    @JSONField(name = "deviceColor")
    @JsonProperty("deviceColor")
    private String deviceColor;
    /**
     * 模板颜色
     */
    @JSONField(name = "templateColor")
    @JsonProperty("templateColor")
    private String templateColor;
}
