package com.vanvov.modules.common.domain;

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
     * 类型
     */
    private final String type;
    /**
     * 绘制结果
     */
    private final BufferedImage buffer;

    public EptTemplateBytes(EptAttribute attribute, BufferedImage buffer) {
        this.x = attribute.getX();
        this.y = attribute.getY();
        this.z = attribute.getZ();
        this.type = attribute.getType();
        this.buffer = buffer;
    }
}
