package com.vanvov.common.utils.paint;

import java.awt.image.BufferedImage;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/4 下午11:15
 * @description: 像素级处理
 */
public final class SnakeRGB {
    public enum SnakeColor {
        /**
         * 抖动的颜色: 黑白、黑白红、黑白黄
         */
        BLACK_WITHE, BLACK_WITHE_RED, BLACK_WITHE_YELLOW
    }

    /**
     * 二值化颜色类
     *
     * @author duxuefu
     */
    public static class RGBTriple {
        private final byte[] channels;

        public RGBTriple(int R, int G, int B) {
            channels = new byte[]{(byte) R, (byte) G, (byte) B};
        }
    }

    /**
     * @param color 颜色
     */
    public static SnakeColor str2snakeColor(String color) {

        if ("黑白红".equals(color)) return SnakeColor.BLACK_WITHE_RED;

        if ("黑白黄".equals(color)) return SnakeColor.BLACK_WITHE_YELLOW;

        return SnakeColor.BLACK_WITHE;
    }

    /**
     * @param a R/G/B 单通道颜色值
     * @param b 偏移量
     */
    private static byte plus_truncate_uchar(byte a, int b) {
        // 黑色
        if ((a & 0xff) + b < 0) {
            return 0;
        }
        // 白色
        if ((a & 0xff) + b > 255) {
            return (byte) 0xff;
        }
        // 0 < rgb < 255
        return (byte) (a + b);
    }

    /**
     * 取二值化屏幕类型
     *
     * @param color 抖动颜色
     */
    public static RGBTriple[] getPalette(SnakeColor color) {
        //黑白红价签
        if (color == SnakeColor.BLACK_WITHE_RED) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0)};
        }
        //黑白黄价签
        if (color == SnakeColor.BLACK_WITHE_YELLOW) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 255, 0)};
        }
        //黑白价签
        return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)};
    }

    /**
     * @param color   颜色
     * @param palette 查找颜色
     */
    public static byte findNearestColor(RGBTriple color, RGBTriple[] palette) {
        // 方差
        int minDistanceSquared = 255 * 255 + 255 * 255 + 255 * 255 + 1;
        byte bestIndex = 0;
        for (byte i = 0; i < palette.length; i++) {
            int Rdiff = (color.channels[0] & 0xff) - (palette[i].channels[0] & 0xff);
            int Gdiff = (color.channels[1] & 0xff) - (palette[i].channels[1] & 0xff);
            int Bdiff = (color.channels[2] & 0xff) - (palette[i].channels[2] & 0xff);
            int distanceSquared = Rdiff * Rdiff + Gdiff * Gdiff + Bdiff * Bdiff;
            if (distanceSquared < minDistanceSquared) {
                minDistanceSquared = distanceSquared;
                bestIndex = i;
            }
        }
        return bestIndex;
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
                RGBTriple currentPixel = image[y][x];
                byte index = findNearestColor(currentPixel, palette);
                bytes[y][x] = index;
                // RGB 三通道
                for (int i = 0; i < 3; i++) {
                    // 当前像素颜色通道与目标颜色通道的差值
                    int error = (currentPixel.channels[i] & 0xff) - (palette[index].channels[i] & 0xff);
                    // 第y行x+1列
                    if (x + 1 < image[y].length) {
                        image[y][x + 1].channels[i] = plus_truncate_uchar(image[y][x + 1].channels[i], (error * 7) >> 4);
                        // y+1行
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
     * @param bufferedImage    原图
     * @param newBufferedImage 二值化后图片
     * @param color            抖动颜色
     */
    public static void floydSteinberg(BufferedImage bufferedImage, BufferedImage newBufferedImage, SnakeColor color) {

        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();
        RGBTriple[][] image = new RGBTriple[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                int pixel = bufferedImage.getRGB(i, j);
                int rx = (pixel & 0xff0000) >> 16;
                int gx = (pixel & 0xff00) >> 8;
                int bx = (pixel & 0xff);
                RGBTriple rgbTriple = new RGBTriple(rx, gx, bx);
                image[i][j] = rgbTriple;
            }
        }
        byte[][] to = floydSteinbergDither(image, getPalette(color));
        for (int i = 0; i < to.length; i++) {
            for (int j = 0; j < to[i].length; j++) {
                if (to[i][j] == 0) {
                    // 处理黑色
                    newBufferedImage.setRGB(i, j, 0);
                } else if (to[i][j] == 1) {
                    // 处理白色
                    newBufferedImage.setRGB(i, j, (255 << 16) + (255 << 8) + 255);
                } else if (to[i][j] == 2 && color == SnakeColor.BLACK_WITHE_RED) {
                    // 处理红色
                    newBufferedImage.setRGB(i, j, (255 << 16));
                } else if (to[i][j] == 2 && color == SnakeColor.BLACK_WITHE_YELLOW) {
                    // 处理黄色
                    newBufferedImage.setRGB(i, j, (255 << 16) + (255 << 8));
                }
            }
        }
    }

    /**
     * 图片分层
     *
     * @param buffer 源图
     * @param target 拆图颜色 0灰色  1黑白 2红白  3 黄白
     * @param degree 旋转
     * @return 二值化后的图
     */
    public static BufferedImage[] extractPixels(BufferedImage buffer, int[] target, int degree) {
        int width = buffer.getWidth();
        int height = buffer.getHeight();
        boolean flip = degree != 0;
        BufferedImage[] cache = new BufferedImage[target.length];
        for (int i = 0; i < cache.length; i++) {
            if (flip) {
                //noinspection SuspiciousNameCombination
                cache[i] = new BufferedImage(height, width, BufferedImage.TYPE_BYTE_BINARY);
            } else {
                cache[i] = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);
            }
        }
        // 白色
        int white = (255 << 24) | (255 << 16) | (255 << 8) | 255;

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                // 颜色
                int pixel = buffer.getRGB(i, j);
                // 灰度
                int ax = (pixel >> 24) & 0xff;
                // 红色
                int rx = (pixel >> 16) & 0xff;
                // 绿色
                int gx = (pixel >> 8) & 0xff;
                // 蓝色
                int bx = pixel & 0xff;

                int avg = (rx + gx + bx) / 3;

                int gray = (ax << 24) | (avg << 16) | (avg << 8) | avg;
                int index = 0;
                for (int type : target) {
                    int x = flip ? j : i;
                    int y = flip ? (width - i - 1) : j;
                    if (type == 0) {// 灰色
                        cache[index].setRGB(x, y, gray);
                    } else if (type == 1) {// 黑色
                        byte near = findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 0, 0)});
                        cache[index].setRGB(x, y, near == 0 ? pixel : white);
                    } else if (type == 2 || type == 3) {// 红白/黄白
                        byte near = findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, (type == 2) ? 0 : 255, 0)});
                        if (near == 0) {
                            cache[index].setRGB(x, y, white);
                        } else {
                            cache[index].setRGB(x, y, pixel);
                        }
                    }
                    index++;
                }
            }
        }
        return cache;
    }
}