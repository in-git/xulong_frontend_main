package com.sunlux;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/6
 */
public class ESL {
    /**
     * @param color 取色板
     * @param rgb   颜色值
     */
    public static native int rgb(String color, int rgb);

    /**
     * @param rgb  纯色
     * @param type 0黑白 1红白 2黄白
     */
    public static native int rgbBin(int rgb, int type);
}
