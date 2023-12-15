package com.vanvov.common.utils.paint;

import lombok.Getter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/13
 */
@Getter
public class RGBPixels {
    /**
     * 横轴坐标
     */
    private final int x;
    /**
     * 纵轴坐标
     */
    private final int y;
    /**
     * 颜色
     */
    private final int rgb;

    public RGBPixels(int x, int y, int rgb) {
        this.x = x;
        this.y = y;
        this.rgb = rgb;
    }
}
