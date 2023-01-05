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
     * 所在父组件的横轴
     */
    private final int x;
    /**
     * 所在父组件的纵轴
     */
    private final int y;
    /**
     * 图层
     */
    private final int z;
    /**
     * 绘制结果
     */
    private final BufferedImage buffer;

    public EptTemplateBytes(EptElement element, BufferedImage buffer) {
        this.x = element.getX();
        this.y = element.getY();
        this.z = element.getZ();
        this.buffer = buffer;
    }
}
