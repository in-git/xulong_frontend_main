package com.vanvov.common.utils.paint;

import java.awt.image.BufferedImage;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/4 下午11:15
 * @description: 像素级处理
 */
public final class ShakeRGB {
    public enum ShakeColor {
        /**
         * 抖动的颜色: 黑白、黑白红、黑白黄
         */
        BLACK_WITHE, BLACK_WITHE_RED, BLACK_WITHE_YELLOW, BLACK_WITHE_RED_YELLOW;
    }

    /**
     * @param color 颜色
     */
    public static ShakeColor findShakeColor(String color) {

        if ("黑白红".equals(color) || "1".equals(color)) return ShakeColor.BLACK_WITHE_RED;

        if ("黑白黄".equals(color) || "2".equals(color)) return ShakeColor.BLACK_WITHE_YELLOW;

        if ("黑白红黄".equals(color) || "3".equals(color)) return ShakeColor.BLACK_WITHE_RED_YELLOW;

        return ShakeColor.BLACK_WITHE;
    }

    /**
     * 二值化调色板
     *
     * @author duxuefu
     */
    public static class RGBTriple {
        private final byte[] channels;

        public RGBTriple(int r, int g, int b) {
            channels = new byte[]{(byte) r, (byte) g, (byte) b};
        }
    }

    /**
     * 取二值化屏幕类型
     *
     * @param color 抖动颜色
     */
    public static RGBTriple[] getPalette(ShakeColor color) {
        if (color == ShakeColor.BLACK_WITHE_RED) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0)};
        }
        if (color == ShakeColor.BLACK_WITHE_YELLOW) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 255, 0)};
        }
        if (color == ShakeColor.BLACK_WITHE_RED_YELLOW) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0), new RGBTriple(255, 255, 0)};
        }
        return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)};
    }

    /**
     * @param a R/G/B 单通道颜色值
     * @param b 偏移量
     */
    private static byte plus_truncate_uchar(byte a, int b) {
        // 黑色
        if ((a & 0xff) + b < 0) return 0;
        // 白色
        if ((a & 0xff) + b > 255) return (byte) 0xff;
        // 其他颜色
        return (byte) (a + b);
    }

    /**
     * 根据最小方差匹配颜色
     *
     * @param color   颜色
     * @param palette 调色板
     */
    public static byte findNearestColor(RGBTriple color, RGBTriple[] palette) {
        // 最小平方差
        int mindistancesquared = 255 * 255 + 255 * 255 + 255 * 255 + 1;
        // 面板索引
        byte bestindex = 0;
        for (byte i = 0; i < palette.length; i++) {
            int rdiff = (color.channels[0] & 0xff) - (palette[i].channels[0] & 0xff);
            int gdiff = (color.channels[1] & 0xff) - (palette[i].channels[1] & 0xff);
            int bdiff = (color.channels[2] & 0xff) - (palette[i].channels[2] & 0xff);
            int distanceSquared = rdiff * rdiff + gdiff * gdiff + bdiff * bdiff;
            if (distanceSquared < mindistancesquared) {
                mindistancesquared = distanceSquared;
                bestindex = i;
            }
        }
        return bestindex;
    }

    /**
     * 核心算法，二值化处理
     *
     * @param image   图片
     * @param palette 屏幕类型
     * @return 二值化数组， 0表示黑，1表示白，2表示红或黄（假定红和黄色不同时存在）
     */
    private static byte[][] floydSteinbergDither(RGBTriple[][] image, RGBTriple[] palette) {
        // 二值化结果
        byte[][] bytes = new byte[image.length][image[0].length];

        for (int y = 0; y < image.length; y++) {
            for (int x = 0; x < image[y].length; x++) {
                RGBTriple current = image[y][x];
                byte index = findNearestColor(current, palette);
                bytes[y][x] = index;
                // RGB 三通道
                for (int i = 0; i < 3; i++) {
                    // 当前像素颜色通道与目标颜色通道的差值
                    int error = (current.channels[i] & 0xff) - (palette[index].channels[i] & 0xff);
                    if (x + 1 < image[y].length) {
                        image[y][x + 1].channels[i] = plus_truncate_uchar(image[y][x + 1].channels[i], (error * 7) >> 4);
                        if (y + 1 < image.length) {
                            image[y + 1][x].channels[i] = plus_truncate_uchar(image[y + 1][x].channels[i], (error * 4) >> 4);
                            image[y + 1][x + 1].channels[i] = plus_truncate_uchar(image[y + 1][x + 1].channels[i], error >> 4);
                            if (x - 1 > 0) {
                                image[y + 1][x - 1].channels[i] = plus_truncate_uchar(image[y + 1][x - 1].channels[i], (error * 3) >> 4);
                                image[y][x - 1].channels[i] = plus_truncate_uchar(image[y][x - 1].channels[i], (error * 7) >> 4);
                            }
                        }
                    }
                }
            }
        }
        return bytes;
    }

    /**
     * 转换图片
     *
     * @param input  原图
     * @param output 二值化后图片
     * @param color  抖动颜色
     */
    public static void floydSteinberg(BufferedImage input, BufferedImage output, ShakeColor color) {
        int width = input.getWidth();
        int height = input.getHeight();
        RGBTriple[][] image = new RGBTriple[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                int rgb = input.getRGB(i, j);
                int rx = (rgb & 0xff0000) >> 16;
                int gx = (rgb & 0xff00) >> 8;
                int bx = (rgb & 0xff);
                RGBTriple rgbTriple = new RGBTriple(rx, gx, bx);
                image[i][j] = rgbTriple;
            }
        }
        byte[][] to = floydSteinbergDither(image, getPalette(color));
        for (int i = 0; i < to.length; i++) {
            for (int j = 0; j < to[i].length; j++) {
                if (to[i][j] == 0) {
                    // 处理黑色
                    output.setRGB(i, j, 255 << 24);
                } else if (to[i][j] == 1) {
                    // 处理白色
                    output.setRGB(i, j, (255 << 24) + (255 << 16) + (255 << 8) + 255);
                } else if (to[i][j] == 2 && color == ShakeColor.BLACK_WITHE_RED) {
                    // 处理红色
                    output.setRGB(i, j, (255 << 24) + (255 << 16));
                } else if (to[i][j] == 2 && color == ShakeColor.BLACK_WITHE_YELLOW) {
                    // 处理黄色
                    output.setRGB(i, j, (255 << 24) + (255 << 16) + (255 << 8));
                } else if (to[i][j] == 2 && color == ShakeColor.BLACK_WITHE_RED_YELLOW) {
                    // 处理红色
                    output.setRGB(i, j, (255 << 24) + (255 << 16));
                } else if (to[i][j] == 3 && color == ShakeColor.BLACK_WITHE_RED_YELLOW) {
                    // 处理黄色
                    output.setRGB(i, j, (255 << 24) + (255 << 16) + (255 << 8));
                }
            }
        }
    }
}