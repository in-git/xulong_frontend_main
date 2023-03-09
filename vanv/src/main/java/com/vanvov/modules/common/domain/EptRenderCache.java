package com.vanvov.modules.common.domain;

import lombok.Getter;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/15
 * @description: 渲染缓存
 */
@Getter
public class EptRenderCache implements Serializable {
    private final static long serialVersionUID = 1L;
    /**
     * 宽度
     */
    private final int width;
    /**
     * 高度
     */
    private final int height;
    /**
     * 颜色
     */
    private final String deviceColor;
    /**
     * 翻转角度
     */
    private final Long resolution;
    /**
     * 静态组件
     */
    private final List<EptTemplateBytes> templateBytes;
    /**
     * 动态组件
     */
    private final List<EptAttribute> attributes;

    public EptRenderCache(List<EptTemplateBytes> templateBytes, List<EptAttribute> attributes, int width, int height, String deviceColor, Long resolution) {
        this.templateBytes = templateBytes == null ? Collections.emptyList() : templateBytes;
        this.attributes = attributes == null ? Collections.emptyList() : attributes;
        this.width = width;
        this.height = height;
        this.deviceColor = deviceColor;
        this.resolution = resolution;
    }
}
