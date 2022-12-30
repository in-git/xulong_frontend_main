package com.vanvov.modules.template.json;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.awt.image.BufferedImage;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 存储绘制的图像数据的字节
 * @date 2022/12/16
 */
@NoArgsConstructor
@Setter
@Getter
@ToString
public class EptTemplateBytes {
    /**
     * 所在父组件的横轴
     */
    private int x;
    /**
     * 所在父组件的纵轴
     */
    private int y;
    /**
     * 图层
     */
    private int z;
    /**
     * 绘制结果
     */
    private BufferedImage buffer;

}
