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
@Setter
@Getter
@ToString
public class EptTemplateSubs {
    /**
     * 模板id(新建时ID为NULl)
     */
    private Long id;

    /**
     * 模板名称(同一门店名称唯一)
     */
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
     * 缩放显示倍率
     */
    private float scale;

    /**
     * 分屏标识（0单屏 1横向 2纵向）
     */
    private String split;

    /**
     * 模版尺寸ID
     */
    private String resolutionId;

    /**
     * 画布背景色
     */
    private String backgroundColor;

    /**
     * 生成图片颜色
     */
    private String deviceColor;

    /**
     * 模式 (false: ESL true: LCD)
     */
    private boolean lcd;

    /**
     * 方向 (false: 保持不变 true: 宽高对调)
     */
    private boolean orientation;

    /**
     * 组件元素
     */
    @JSONField(name = "components")
    @JsonProperty("components")
    private List<EptAttribute> attributes;

    /**
     * 分屏别名
     */
    private String alias;

    /**
     * 分屏
     */
    private List<EptTemplateSubs> subs;
}