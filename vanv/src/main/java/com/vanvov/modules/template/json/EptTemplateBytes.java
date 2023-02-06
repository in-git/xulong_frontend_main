package com.vanvov.modules.template.json;

import lombok.Getter;
import lombok.ToString;

import java.awt.image.BufferedImage;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 存储绘制的图像数据的字节
 * @date 2022/12/16
 */
@Getter
@ToString
public class EptTemplateBytes {
    /**
     * 横轴偏移量
     */
    private final int x;
    /**
     * 纵轴偏移量
     */
    private final int y;
    /**
     * 图层
     */
    private final int z;
    /**
     * 缩放宽度
     */
    private final int width;
    /**
     * 缩放高度
     */
    private final int height;
    /**
     * 抖动
     */
    private final boolean snake;
    /**
     * 缩放
     */
    private final boolean scale;
    /**
     * 绘制结果
     */
    private final BufferedImage buffer;


    public EptTemplateBytes(EptElement element, BufferedImage buffer) {
        String type = element.getType();
        this.x = element.getX();
        this.y = element.getY();
        this.z = element.getZ();
        this.width = element.getWidth();
        this.height = element.getHeight();
        this.snake = type.contains("image");
        this.scale = type.contains("image") || type.contains("qrcode");
        this.buffer = buffer;
    }
}
