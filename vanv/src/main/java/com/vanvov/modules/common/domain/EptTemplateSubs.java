package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/6
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EptTemplateSubs {
    /**
     * 别名
     */
    @JSONField(name = "alias")
    @JsonProperty("alias")
    private String alias;

    /**
     * 画布颜色
     */
    @JSONField(name = "backgroundColor")
    @JsonProperty("backgroundColor")
    private String backgroundColor;

    /**
     * 设备颜色
     */
    @JSONField(name = "deviceColor")
    @JsonProperty("deviceColor")
    private String deviceColor;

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
     * 组件元素
     */
    @JSONField(name = "components")
    @JsonProperty("components")
    private List<EptAttribute> attributes;
}