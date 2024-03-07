package com.vanvov.common.utils.paint;

import lombok.Getter;

import java.awt.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/8/28
 */
@Getter
public class FontFile {
    /**
     * 文件路径
     */
    private final String file;
    /**
     * 0号字体
     */
    private final Font font;

    public FontFile(String file, Font font) {
        this.file = file;
        this.font = font;
    }
}
