package com.vanvov.modules.v2.common.utils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author: HuangYongLang
 * @Date: 2022/12/18
 * @Description: 点阵字体
 * @Version: 1.0
 */
public class BitmapFonts {
    /**
     * @param string 文本
     * @return 非单字节个数
     */
    public static int greaterOneByte(String string) {
        int count = 0;
        Matcher matcher = Pattern.compile("[^\\x00-\\xff]").matcher(string);
        while (matcher.find()) count++;
        return count;
    }

    /**
     * 单字节
     *
     * @param c   ASCII编码/单字节字符
     * @param in  点阵
     * @param pix 像素
     * @return 单字节的点阵数据(1byte)
     */
    private static byte[] gb2312byte(char c, byte[] in, int pix) throws IOException {
        int remainder = (pix % (1 << 3));
        // (1byte = 8bit)
        int size = pix * ((remainder == 0 ? pix : (pix < 8 ? 8 : (pix - remainder + 8)))) / 16;
        //ascii码在字库里的偏移量
        int offset = (int) c * size;
        byte[] bytes = new byte[size];
        System.out.println("ASCII:" + c + " 偏移:" + offset + " 读取:" + size + "byte");
        try (BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(in))) {
            long skip = bis.skip(offset);
            if (bis.read(bytes, 0, size) != -1) {
                return bytes;
            }
        }
        return new byte[0];
    }

    /**
     * 双字节
     *
     * @param c   中文/双字节字符
     * @param in  点阵
     * @param pix 像素
     * @return 双字节的点阵数据(2byte)
     */
    private static byte[] gb2312bytes(char c, byte[] in, int pix) throws IOException {
        String value = String.valueOf(c);
        byte[] gb2312s = value.getBytes("GB2312");
        //机内码高位字节 = 区码 + 20H + 80H(或区码 + A0H)
        //机内码低位字节 = 位码 + 20H + 80H(或位码 +A0H)
        //点阵起始位置 = ((区码 - 1)*94 + (位码 – 1)) * 汉字点阵字节数
        int x = (gb2312s[0] & 0xff) - 0xA0;
        int y = (gb2312s[1] & 0xff) - 0xA0;
        System.out.println("GB2312: " + (Integer.toHexString(gb2312s[0] & 0xff) + Integer.toHexString(gb2312s[1] & 0xff)).toUpperCase() + " 区码: " + x + " 位码: " + y);
        // 对8取模(求余) 2^0=1 2^1=2 2^2=4 2^3=8
        int remainder = (pix % (1 << 3));
        // (1byte = 8bit)
        int size = pix * ((remainder == 0 ? pix : (pix < 8 ? 8 : (pix - remainder + 8)))) / 8;
        // 起始位置
        int offset = ((x - 1) * 94 + (y - 1)) * size;
        byte[] bytes = new byte[size];
        System.out.println("字符:" + value + " 偏移:" + offset + " 读取:" + size + "byte");
        try (BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(in))) {
            long skip = bis.skip(offset);
            if (bis.read(bytes, 0, size) != -1) {
                return bytes;
            }
        }
        return new byte[0];
    }

    /**
     * @param text 转换矩阵的字符
     * @param pix  像素
     * @return 所有字符的点阵
     */
    public static byte[][] gb2312(String text, int pix) throws IOException {
        if (text == null || text.length() == 0) return new byte[0][0];
        System.out.println("text:" + text + " font size:" + pix);
        InputStream inputStream = BitmapFonts.class.getResourceAsStream("/fonts/HZK" + pix);
        if (inputStream == null) {
            System.err.println("not found file: HZK" + pix);
            return new byte[0][0];
        }
        BufferedInputStream bis = new BufferedInputStream(inputStream);
        int len;
        byte[] cache = new byte[2048];
        try {
            // 拷贝流数据重复利用
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while ((len = bis.read(cache)) != -1) {
                out.write(cache, 0, len);
            }
            byte[] hzk = out.toByteArray();
            System.out.println("hzk.length = " + hzk.length);
            out.reset();

            inputStream = BitmapFonts.class.getResourceAsStream("/fonts/ASC" + (pix == 14 ? 12 : pix));
            if (inputStream == null) {
                System.err.println("not found file: ASC" + pix);
                return new byte[0][0];
            }
            bis = new BufferedInputStream(inputStream);
            while ((len = bis.read(cache)) != -1) {
                out.write(cache, 0, len);
            }
            byte[] asc = out.toByteArray();
            // 文字矩阵
            byte[][] bytes = new byte[text.length()][];
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                // ASCII
                if (c < 0x80) {
                    bytes[i] = gb2312byte(c, asc, pix);
                } else {
                    bytes[i] = gb2312bytes(c, hzk, pix);
                }
            }
            return bytes;
        } finally {
            bis.close();
        }
    }

    /**
     * @param text     绘制的文本
     * @param fontSize 字体大小
     * @param width    文本控件宽度
     * @return 文本图片
     */
    public static BufferedImage drawText(String text, int fontSize, int width) throws IOException {
        // 文字点阵
        byte[][] gb2312bytes = gb2312(text, fontSize);
        // 单行显示无益出时的文本框高度等于字体大小
        int height = fontSize;
        int size_of_char = (fontSize >= 16 ? fontSize / 16 : 1) * 8;
        //文本总长度(像素) fontSize/8
        int pix = size_of_char * text.getBytes("GB2312").length;
        // 文本溢出，计算文本行数
        if (pix > width) {
            // 删除左右多余空间
            width = (width / size_of_char) * size_of_char;
            int wrap = 0;
            for (int i = 0; i < text.length(); i++) {
                int size_char = text.charAt(i) < 0x80 ? size_of_char : size_of_char * 2;
                wrap += size_char;
                if (wrap > width) {
                    height += fontSize;
                    wrap = size_char;
                }
            }
        } else {
            width = pix;
        }
        System.out.println("pix = " + pix + " width = " + width + " height = " + height);
        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // x轴偏移量
        int offsetX = 0;
        // y轴偏移量
        int offsetY = 0;
        // 单个字符逐一处理
        for (byte[] bytes : gb2312bytes) {
            // 步长/字节数
            int step = bytes.length / fontSize;
            // 换行
            if ((offsetX + step * 8) > width) {
                // 把余下的空间填充
                for (int i = offsetX; i < width; i++) {
                    for (int j = 0; j < fontSize; j++) {
                        buffer.setRGB(i, offsetY + j, Color.WHITE.getRGB());
                    }
                }
                offsetX = 0;
                offsetY += fontSize;
            }
            for (int i = 0; i < fontSize; i++) {
                for (int j = 0; j < step; j++) {
                    for (int k = 0; k < 8; k++) {
                        //System.out.println("width = " + width + " height = " + height);
                        //System.out.println("offsetX = " + offsetX + " k = " + k + " j * 8 = " + (j * 8) + " (offsetX + k + j * 8) = " + (offsetX + k + j * 8));
                        //System.out.println("offsetY = " + offsetY + " i = " + i + " (offsetY + i) = " + (offsetY + i));
                        //System.out.println();
                        if (((bytes[step * i + j] >> (7 - k)) & 0x1) == 1) {
                            buffer.setRGB(offsetX + k + j * 8, offsetY + i, Color.BLACK.getRGB());
                        } else {
                            buffer.setRGB(offsetX + k + j * 8, offsetY + i, Color.WHITE.getRGB());
                        }
                    }
                }
            }
            // 横坐标偏移N个字节
            offsetX += step * 8;
        }
        // 填补横轴到尾部的空间
        for (int i = offsetX; i < width; i++) {
            for (int j = 0; j < fontSize; j++) {
                buffer.setRGB(i, offsetY + j, Color.WHITE.getRGB());
            }
        }
        return buffer;
    }

    /**
     * 横向输出效果
     *
     * @param direction true 横向 false 纵向
     */
    public static void gb2312show(byte[][] gb2312bytes, int fontSize, boolean direction) {
        if (direction) {
            for (int i = 0; i < fontSize; i++) {
                for (byte[] bytes : gb2312bytes) {
                    // 步长/字节数
                    int step = bytes.length / fontSize;
                    for (int j = 0; j < step; j++) {
                        for (int k = 0; k < 8; k++) {
                            if (((bytes[step * i + j] >> (7 - k)) & 0x1) == 1) {
                                System.out.print("＠");
                            } else {
                                System.out.print("○");
                            }
                        }
                    }
                }
                System.out.println();
            }
        } else {
            for (byte[] bytes : gb2312bytes) {
                // 步长/字节数
                int step = bytes.length / fontSize;
                for (int i = 0; i < fontSize; i++) {
                    for (int j = 0; j < step; j++) {
                        for (int k = 0; k < 8; k++) {
                            if (((bytes[step * i + j] >> (7 - k)) & 0x1) == 1) {
                                System.out.print("＠");
                            } else {
                                System.out.print("○");
                            }
                        }
                    }
                    System.out.println();
                }
            }
        }
    }
}
