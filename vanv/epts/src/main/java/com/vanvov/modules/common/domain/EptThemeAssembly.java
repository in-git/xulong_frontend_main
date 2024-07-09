package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 组件
 * @date 2024/6/18
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class EptThemeAssembly implements Serializable {
    /**
     * 组件ID
     */
    private String id;
    /**
     * 组件ID
     */
    private Long templateId;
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
     * 排序
     */
    @JSONField(name = "z")
    @JsonProperty("z")
    private int z;

    /**
     * 绑定的商品
     */
    private Long[] productIds;
}
