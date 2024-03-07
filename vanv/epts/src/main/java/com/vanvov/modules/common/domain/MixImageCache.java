package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.awt.image.BufferedImage;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/20
 */
@NoArgsConstructor
@Getter
public class MixImageCache {
    /**
     * 横轴坐标
     */
    private int x;
    /**
     * 纵轴坐标
     */
    private int y;
    /**
     * 图像数据
     */
    private BufferedImage cache;

    public MixImageCache(int x, int y, BufferedImage cache) {
        this.x = x;
        this.y = y;
        this.cache = cache;
    }
}
