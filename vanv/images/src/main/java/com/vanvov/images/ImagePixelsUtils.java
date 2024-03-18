package com.vanvov.images;


import com.vanvov.images.rgb.ShakeRGB;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/3/14
 */
public final class ImagePixelsUtils {
    /**
     * 将 黑白红/黄 拆分成 黑白、红白/黄白 多二值化图
     *
     * @param input       输入图像
     * @param rotate      旋转角度
     * @param deviceColor 目标颜色
     * @param func        回调
     */
    public static <T> T splitPixels(BufferedImage input, int rotate, String deviceColor, Function<List<BufferedImage>, T> func) {
        if (input == null) {
            return func.apply(new ArrayList<>());
        }
        // 颜色
        ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(deviceColor);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;

        // 旋转
        boolean degree = rotate != 0;
        // 高度
        int width = input.getWidth();
        // 高度
        int height = input.getHeight();

        // 黑白
        BufferedImage bwCache = new BufferedImage(degree ? height : width, degree ? width : height, BufferedImage.TYPE_BYTE_BINARY);
        // 红白
        BufferedImage rwCache = new BufferedImage(degree ? height : width, degree ? width : height, BufferedImage.TYPE_BYTE_BINARY);

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                int rgb = input.getRGB(i, j);
                // 透明
                if (((rgb >> 24) & 0xff) == 0) continue;
                // 红色
                int rx = (rgb >> 16) & 0xff;
                // 绿色
                int gx = (rgb >> 8) & 0xff;
                // 蓝色
                int bx = rgb & 0xff;
                // 颜色近似值
                byte near = ShakeRGB.findNearestColor(new ShakeRGB.RGBTriple(rx, gx, bx), triples);

                int x = degree ? j : i;
                int y = degree ? width - i - 1 : j;
                if (near == 0) {
                    bwCache.setRGB(x, y, black);// 提取黑色
                } else if (near == 1) {
                    rwCache.setRGB(x, y, rgb);// // 提取红色/黄色
                } else {
                    bwCache.setRGB(x, y, white);
                    rwCache.setRGB(x, y, white);
                }
            }
        }
        return func.apply(List.of(bwCache, rwCache));
    }
}
