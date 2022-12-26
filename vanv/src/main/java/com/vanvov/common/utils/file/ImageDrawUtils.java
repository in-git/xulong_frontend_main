package com.vanvov.common.utils.file;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.json.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.AttributedString;
import java.util.List;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/24 8:49
 * @description:
 */
@Slf4j
public class ImageDrawUtils {
    /**
     * 图片格式
     */
    public final static String IMAGE_FORMAT = "bmp" ;
    /**
     * 预览格式
     */
    public final static String PREVIEW_FORMAT = "png" ;
    /**
     * 默认字体
     */
    public final static String DEFAULT_TEXT_FONT_FAMILY = "微软雅黑" ;
    /**
     * 逆时针90度（单位：角度）
     */
    public final static int IMAGE_DEGREE = -90;
    /**
     * 黑白屏
     */
    public final static int PALETTE_BW = 0;
    /**
     * 黑白红屏
     */
    public final static int PALETTE_BWR = 1;
    /**
     * 黑白黄屏
     */
    public final static int PALETTE_BWY = 2;

    /**
     * 二值化颜色类
     *
     * @author duxuefu
     * @date 2019-09-16
     */
    public static class RGBTriple {

        final byte[] channels;

        RGBTriple(int R, int G, int B) {
            channels = new byte[]{(byte) R, (byte) G, (byte) B};
        }

    }

    /**
     * 取二值化屏幕类型
     *
     * @param deviceType 屏幕类型
     * @return RGBTriple[]
     */
    private static RGBTriple[] getPalette(int deviceType) {
        //黑白红价签
        if (deviceType == 1) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0)};

        }
        //黑白黄价签
        if (deviceType == 2) {
            return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 255, 0)};
        }
        //黑白价签
        return new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)};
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

                for (int i = 0; i < 3; i++) {
                    int error = (currentPixel.channels[i] & 0xff) - (palette[index].channels[i] & 0xff);
                    if (x + 1 < image[0].length) {
                        image[y][x + 1].channels[i] = plus_truncate_uchar(image[y][x + 1].channels[i], (error * 7) >> 4);
                    }
                    if (y + 1 < image.length) {
                        if (x - 1 > 0) {
                            image[y + 1][x - 1].channels[i] = plus_truncate_uchar(image[y + 1][x - 1].channels[i], (error * 3) >> 4);
                        }
                        image[y + 1][x].channels[i] = plus_truncate_uchar(image[y + 1][x].channels[i], (error * 5) >> 4);
                        if (x + 1 < image[0].length) {
                            image[y + 1][x + 1].channels[i] = plus_truncate_uchar(image[y + 1][x + 1].channels[i], (error) >> 4);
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
     * @param deviceType       屏幕类型
     */
    public static void floydSteinberg(BufferedImage bufferedImage, BufferedImage newBufferedImage, int deviceType) {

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
        byte[][] to = floydSteinbergDither(image, getPalette(deviceType));
        for (int i = 0; i < to.length; i++) {
            for (int j = 0; j < to[i].length; j++) {
                if (to[i][j] == 0) {
                    // 处理黑色
                    newBufferedImage.setRGB(i, j, 0);
                } else if (to[i][j] == 1) {
                    // 处理白色
                    newBufferedImage.setRGB(i, j, (255 << 16) + (255 << 8) + 255);
                } else if (to[i][j] == 2 && deviceType == 1) {
                    // 处理红色
                    newBufferedImage.setRGB(i, j, (255 << 16));
                } else if (to[i][j] == 2 && deviceType == 2) {
                    // 处理黄色
                    newBufferedImage.setRGB(i, j, (255 << 16) + (255 << 8));
                }
            }
        }
    }


    /**
     * @param a
     * @param b
     * @return
     */
    private static byte plus_truncate_uchar(byte a, int b) {
        if ((a & 0xff) + b < 0) {
            return 0;
        } else if ((a & 0xff) + b > 255) {
            return (byte) 255;
        } else {
            return (byte) (a + b);
        }
    }

    /**
     * @param color
     * @param palette
     * @return
     */
    private static byte findNearestColor(RGBTriple color, RGBTriple[] palette) {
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
     * 图片分层
     *
     * @param image 源图
     * @param type  颜色 0灰色  1黑白 2红白  3 黄白
     * @return 二值化后的图
     */
    public static BufferedImage extractImagePixels(BufferedImage image, int type) {
        int width = image.getWidth();
        int height = image.getHeight();

        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);
        // 白色
        int white = (255 << 24) | (255 << 16) | (255 << 8) | 255;

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                // 颜色
                int pixel = image.getRGB(i, j);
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
                // 灰色
                if (type == 0) {
                    cache.setRGB(i, j, gray);
                    continue;
                }
                // 黑白
                if (type == 1) {
                    byte near = findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)});
                    if (near == 0) {
                        cache.setRGB(i, j, 0);
                    } else {
                        cache.setRGB(i, j, white);
                    }
                    continue;
                }
                // 红白/黄白
                if (type == 2 || type == 3) {
                    byte near = findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, (type == 2) ? 0 : 255, 0)});
                    if (near == 0) {
                        cache.setRGB(i, j, white);
                    } else {
                        cache.setRGB(i, j, pixel);
                    }
                }

            }
        }

        // 降噪
/*        if (type == 1) {
            for (int i = 3; i < width; i += 3) {
                for (int j = 3; j < height; j += 3) {
                    // 黑点个数
                    int count = 0;
                    // 计算黑点个数
                    for (int x = i - 3; (x < i + 3) && (x < width); x++) {
                        for (int y = j - 3; (y < j + 3) && (y < height); y++) {
                            int pixel = cache.getRGB(x, y);
                            int rx = (pixel >> 16) & 0xff;
                            int gx = (pixel >> 8) & 0xff;
                            int bx = pixel & 0xff;
                            // 黑点
                            if (findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)}) == 0)
                                count++;
                        }
                    }

                    for (int x = i - 3; (x < i + 3) && (x < width); x++) {
                        for (int y = j - 3; (y < j + 3) && (y < height); y++) {

                            if (count < 3) {
                                cache.setRGB(x, y, (255 << 24) | (255 << 16) | (255 << 8) | 255);
                            }

                        }
                    }

                }
            }
        }*/
        return cache;
    }


    /**
     * 颜色转换
     *
     * @param colorStr 颜色名
     * @return 颜色
     */
    public static Color str2color(String colorStr) {
        // 透明色
        if (colorStr == null || "transparent".equalsIgnoreCase(colorStr)) {
            return new Color(255, 255, 255, 0);
        }
        try {
            Field field = Color.class.getField(colorStr);
            return ((Color) field.get(null));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("没有与[" + colorStr + "]相关的颜色", e);
            return Color.WHITE;
        }
    }

    /**
     * 解码转成字节
     *
     * @param base64 base64串
     */
    private static byte[] baseStr2bytes(String base64) throws IOException {
        if (base64 == null || base64.length() == 0) return new byte[0];
        // 截取有效部分
        if (base64.startsWith("data:image")) {
            base64 = base64.substring(base64.indexOf(",") + 1);
        }
        return Base64.getDecoder().decode(base64);
    }

    /**
     * @param base64 base64串
     */
    public static BufferedImage drawImageByBase64(String base64) {
        try {
            byte[] bytes = baseStr2bytes(base64);
            if (bytes.length == 0) {
                throw new CustomException("bytes size is zero!");
            }
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            throw new CustomException("draw image by base64 error!", e);
        }
    }

    /**
     * 绘制形状
     *
     * @param element 图形参数
     */
    private static BufferedImage drawShape(EptElement element) {
        BufferedImage shape = new BufferedImage(element.getWidth(), element.getHeight(), BufferedImage.TYPE_INT_RGB);
        // 背景色
        Color bgColor = str2color(element.getBgColor());
        // 边框宽度
        int borderWidth = element.getBorderWidth();
        // 边框颜色
        Color borderColor = str2color(element.getBorderColor());
        // 圆角
        int radius = element.getBorderRadius();

        Graphics2D g2d = shape.createGraphics();
        // 设置背景色
        g2d.setBackground(bgColor);
        // 填充
        g2d.fillRect(0, 0, element.getWidth(), element.getHeight());
        // 设置画笔颜色
        g2d.setColor(borderColor);
        if ("rect".equalsIgnoreCase(element.getType())) {
            // 绘制外矩形
            g2d.fillRoundRect(0, 0, element.getWidth(), element.getHeight(), radius, radius);
            g2d.drawRoundRect(borderWidth, borderWidth < element.getWidth() ? borderWidth : 0, element.getWidth() - borderWidth * 2, element.getHeight() - borderWidth * 2, radius, radius);
            // 设置内矩形颜色
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(borderWidth, borderWidth < element.getWidth() ? borderWidth : 0, element.getWidth() - borderWidth * 2, element.getHeight() - borderWidth * 2, radius, radius);
        }
        g2d.dispose();

        return shape;
    }

    /**
     * 生成二维码
     *
     * @param content 内容
     * @param width   宽度
     * @param height  高度
     * @param margin  边距
     * @param qrColor 前景色
     * @param bgColor 背景色
     */
    private static BufferedImage drawQRCode(String content, int width, int height, int margin, Color qrColor, Color bgColor) throws WriterException {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        // 定义二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 设置编码
        hints.put(EncodeHintType.CHARACTER_SET, "UTF8");
        // 设置容错等级
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        // 设置边距，默认为5
        hints.put(EncodeHintType.MARGIN, margin);

        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        // 指定二维码的前景色、背景色
        MatrixToImageConfig matrixToImgCfg = new MatrixToImageConfig(qrColor.getRGB(), bgColor.getRGB());

        return MatrixToImageWriter.toBufferedImage(bitMatrix, matrixToImgCfg);
    }

    /**
     * @param json 二维码属性
     */
    public static BufferedImage drawQRCode(@NotNull(message = "qr_code json unable null") EptQrCode json) throws WriterException {
        String context = json.getContext();
        context = StringUtils.isBlank(context) ? "http://www.xl-scan.cn/" : context;
        return drawQRCode(context, json.getSize(), json.getSize(), json.getMargin(), str2color(json.getFwColor()), str2color(json.getBgColor()));
    }

    /**
     * 生成条形码
     *
     * @param context  条形码内容
     * @param width    宽度
     * @param height   高度
     * @param barColor 前景色
     * @param bgColor  背景色
     */
    private static BufferedImage drawBarCode(String context, int width, int height, int margin, Color barColor, Color bgColor) throws WriterException {

        Writer writer = new Code128Writer();
        // 定义二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 设置编码
        hints.put(EncodeHintType.CHARACTER_SET, "UTF8");
        // 设置边距，默认为5
        hints.put(EncodeHintType.MARGIN, margin);

        BitMatrix bitMatrix = writer.encode(context, BarcodeFormat.CODE_128, width, height, hints);

        // 指定条形码前景色、背景色
        MatrixToImageConfig imageConfig = new MatrixToImageConfig(barColor.getRGB(), bgColor.getRGB());

        return MatrixToImageWriter.toBufferedImage(bitMatrix, imageConfig);
    }

    /**
     * @param json 条码属性
     */
    public static BufferedImage drawBarCode(@NotNull(message = "bar_code json unable null") EptBarCode json) throws WriterException {
        String barText = json.getBarText();
        barText = StringUtils.isBlank(barText) ? "http://www.xl-scan.cn/" : barText;
        return drawBarCode(barText, json.getWidth(), json.getHeight(), json.getMargin(), str2color(json.getLineColor()), str2color(json.getBgColor()));
    }

    /**
     * @param element 图像信息
     */
    private static BufferedImage drawImage(EptElement element, String deviceColor) {
        try {
            byte[] bytes = baseStr2bytes(element.getBase64());
            if (bytes.length == 0) return null;
            // 原图
            BufferedImage buffer = ImageIO.read(new ByteArrayInputStream(bytes));
            if (buffer == null) return null;
            // 抖动
            int targetColor = "黑白红".equals(deviceColor) ? PALETTE_BWR : ("黑白黄".equals(deviceColor) ? PALETTE_BWY : PALETTE_BW);
            floydSteinberg(buffer, buffer, targetColor);
            // 缩放
            Image scaled = buffer.getScaledInstance(element.getWidth(), element.getHeight(), Image.SCALE_SMOOTH);
            return ImgUtil.toBufferedImage(scaled);
        } catch (IOException e) {
            log.error("base64转图片错误:", e);
            return null;
        }
    }

    /**
     * @param element 文本组件信息
     * @link <a href="https://www.jianshu.com/p/9c6e86672618">...</a>
     */
    @SneakyThrows
    private static BufferedImage drawText(EptElement element) {
        if (StringUtils.isBlank(element.getText())) return null;
        // 文本
        String text = element.getText();
        // 文本颜色
        Color textColor = str2color(element.getTextColor());
        //背景色
        Color bgColor = str2color(element.getBgColor());
        // 默认字体大小
        int fontSize = 12;
        // 字号必须为整数
        if (Pattern.matches("[0-9]+", element.getFontSize())) {
            int integer = Integer.parseInt(element.getFontSize());
            fontSize = integer == 0 ? 12 : integer;
        }
        int width = element.getWidth();
        int height = element.getHeight();

        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        //underline、line-through
        String decoration = element.getDecoration();

        int fontStyle = Font.PLAIN;
        if ("italic".equalsIgnoreCase(element.getFontStyle())) {
            fontStyle = Font.ITALIC;
        }
        if (element.isBold()) {
            fontStyle += Font.BOLD;
        }

        Font font = new Font(StringUtils.isBlank(element.getFontFamily()) ? DEFAULT_TEXT_FONT_FAMILY : element.getFontFamily(), fontStyle, fontSize);
        // 给文本设置样式
        AttributedString attr = new AttributedString(text);
        attr.addAttribute(TextAttribute.FONT, font);
        attr.addAttribute(TextAttribute.FOREGROUND, textColor);
        attr.addAttribute(TextAttribute.BACKGROUND, bgColor);

        if ("underline".equalsIgnoreCase(decoration)) {
            attr.addAttribute(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        }
        if ("line-through".equalsIgnoreCase(decoration)) {
            attr.addAttribute(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
        }
        Graphics2D g2d = buffer.createGraphics();
        g2d.fillRect(0, 0, width, height);
        // 度量字体
        FontMetrics metrics = g2d.getFontMetrics(font);
        int t = metrics.stringWidth(text);
        System.out.println("element = " + element);
        // 消除文字锯齿
        //g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // 消除画图锯
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);

        g2d.drawString(attr.getIterator(), (width - t) / 2, height / 2 + 3);
        g2d.dispose();
        return buffer;
    }

    /**
     * 绘制子元素
     *
     * @param elements 待绘制的元素
     * @return 绘制后的数据字节
     */
    private static List<EptTemplateBytes> drawElements(List<EptElement> elements, String deviceColor) throws WriterException {
        List<EptTemplateBytes> eptTemplateBytes = new ArrayList<>();
        EptTemplateBytes templateByte;
        for (EptElement element : elements) {
            // 可绘制的图形
            String type = element.getType();

            templateByte = new EptTemplateBytes();
            templateByte.setX(element.getX());
            templateByte.setY(element.getY());
            templateByte.setZ(element.getZ());
            // 文本
            if ("text".equalsIgnoreCase(type) || "d-text".equalsIgnoreCase(type)) {
                if (element.getText() == null || element.getText().length() == 0) continue;
                BufferedImage image = drawText(element);
                if (image == null) continue;
                templateByte.setBuffer(image);
                eptTemplateBytes.add(templateByte);
                continue;
            }
            // 条码
            if ("barcode".equalsIgnoreCase(type) || ("d-barcode".equalsIgnoreCase(type))) {
                if (element.getBarCode() == null) continue;
                EptBarCode eptBarCode = element.getBarCode();
                eptBarCode.setWidth(element.getWidth());
                eptBarCode.setHeight(element.getHeight());

                BufferedImage barCode = drawBarCode(element.getBarCode());
                templateByte.setBuffer(barCode);
                eptTemplateBytes.add(templateByte);
                continue;
            }
            // 二维码
            if (("qrcode".equalsIgnoreCase(type) || ("d-qrcode".equalsIgnoreCase(type)))) {
                if (element.getQrCode() == null) continue;
                EptQrCode eptQrCode = element.getQrCode();
                eptQrCode.setSize(element.getWidth());

                BufferedImage qrCode = drawQRCode(eptQrCode);
                templateByte.setBuffer(qrCode);
                eptTemplateBytes.add(templateByte);
                continue;
            }
            // 矩形
            if ("rect".equalsIgnoreCase(type)) {
                BufferedImage shape = drawShape(element);
                templateByte.setBuffer(shape);
                eptTemplateBytes.add(templateByte);
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(type)) {
                BufferedImage image = drawImage(element, deviceColor);
                if (image == null) continue;
                templateByte.setBuffer(image);
                eptTemplateBytes.add(templateByte);
            }
        }
        return eptTemplateBytes;
    }


    /**
     * @param json    模板数据
     * @param preview 绘制预览
     */

    public static BufferedImage drawElements(@NotNull(message = "template json not be null") EptTemplateJson json, boolean preview) {
        EptCanvas canvas = json.getStage();
        if (canvas == null) {
            throw new CustomException("JSON not found canvas data！");
        }
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 背景色
        g2d.setColor(Color.WHITE);
        // 矩形画布
        g2d.fillRect(0, 0, width, height);
        // 没有图形需要绘制
        List<EptElement> elementList = json.getTemplateList();
        if (elementList == null || elementList.size() == 0) {
            log.warn("not found any element!");
            g2d.dispose();
            return buffer;
        }
        // 预览绘制
        elementList = elementList.stream().filter(t -> {
            String type = t.getType();
            // 为设定的行为不绘制
            if (StringUtils.isBlank(type)) return false;
            // 预览绘制或静态绘制
            return !type.startsWith("d-") || preview;
        }).collect(Collectors.toList());
        if (elementList.size() == 0) {
            log.warn("not found any element or static element!");
            g2d.dispose();
            return buffer;
        }
        // 设备颜色
        String deviceColor = canvas.getDeviceColor();
        try {
            List<EptTemplateBytes> templateBytes = drawElements(elementList, deviceColor);
            // 按图层排序在绘制，防止错位
            templateBytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> g2d.drawImage(t.getBuffer(), t.getX(), t.getY(), null));
        } catch (WriterException e) {
            throw new CustomException("json write to image error!", e);
        } finally {
            g2d.dispose();
        }
        return buffer;
    }

    /**
     * @param templates 模板数据
     * @param goods     商品数据
     * @param image     临时图片
     */
    public static void json2image(List<EmbeddedRegion> templates, Map<String, Object> goods, BufferedImage image) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
        // 静态信息
        if (image == null) {
            throw new CustomException("请传入静态绘制信息");
        }
        // 没有动态属性需要绘制
        if (templates == null || templates.isEmpty()) return;
        //没有额外的动态属性值
        if (goods == null) return;
        // 拷贝一份操作
        List<EmbeddedRegion> templateList = JSON.parseArray(JSON.toJSONString(templates), EmbeddedRegion.class);

        Graphics2D g2d = image.createGraphics();

        String shapeType;
        for (EmbeddedRegion template : templateList) {
            shapeType = template.getShapeClass();
            // 条形码
            if ("d-barcode".equalsIgnoreCase(shapeType)) {
                String code = (String) goods.get(template.getFieldCode());
                template.setText(StrUtil.isNotEmpty(code) ? code : "http://www.xl-scan.cn/");

                EptBarCode eptBarCode = JSON.parseObject(template.getJsonBarcode().toJSONString(), EptBarCode.class);
                eptBarCode.setWidth(template.getWidth());
                eptBarCode.setHeight(template.getHeight());
                eptBarCode.setBarText(template.getText());

                BufferedImage barCode = drawBarCode(eptBarCode);

                g2d.drawImage(barCode, template.getOffsetX(), template.getOffsetY(), null);
                continue;
            }
            //  二维码
            if ("d-qrcode".equalsIgnoreCase(shapeType)) {
                String url = (String) goods.get(template.getFieldCode());
                template.setText(StrUtil.isNotEmpty(url) ? url : "http://www.xl-scan.cn/");

                EptQrCode eptQrCode = JSON.parseObject(template.getJsonQrcode().toJSONString(), EptQrCode.class);
                eptQrCode.setSize(template.getWidth());
                eptQrCode.setContext(template.getText());

                BufferedImage qrCode = drawQRCode(eptQrCode);
                g2d.drawImage(qrCode, template.getOffsetX(), template.getOffsetY(), null);
                continue;
            }
            if ("d-text".equalsIgnoreCase(shapeType)) {
                String name = template.getFieldCode();
                String value = " " ;
                if (goods.containsKey(name)) {
                    Object obj = goods.get(name);
                    value = obj == null ? " " : String.valueOf(obj);
                }
                String text = template.getText();
                // 替换商品内容
                text = text.replaceAll("\\{\\{.+}}", value);
                template.setText(text);
                ImageBackendingUtils.textDraw(image, template);
            }
        }
        g2d.dispose();
    }

    /**
     * @param object 绘图JSON对象
     * @return 动态属性
     */
    public static List<EmbeddedRegion> json2templates(JSONObject object) {

        if (object == null || object.isEmpty()) {
            return new ArrayList<>();
        }

        if (!object.containsKey("templateList")) {
            return new ArrayList<>();
        }
        //  读取图形信息
        List<EmbeddedRegion> templates = object.getObject("templateList", new TypeReference<List<EmbeddedRegion>>() {
        });

        templates = templates.stream().sorted(Comparator.comparingInt(EmbeddedRegion::getZOrder)).collect(Collectors.toList());

        return templates.stream().filter(t -> "d-text".equalsIgnoreCase(t.getShapeClass()) || "d-qrcode".equalsIgnoreCase(t.getShapeClass()) || "d-barcode".equalsIgnoreCase(t.getShapeClass())).collect(Collectors.toList());
    }

    /**
     * 根据json描述绘制图片
     *
     * @param object  模板信息
     * @param dynamic 是否生成动态模板[默认值]
     * @return 返回图片信息
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static BufferedImage json2image(JSONObject object, boolean dynamic) throws NoSuchFieldException, IllegalAccessException, IOException, WriterException {
        if (object == null || object.isEmpty()) {
            throw new CustomException("接收到的JSON为空");
        }
        if (!(object.containsKey("stage") && object.containsKey("templateList"))) {
            throw new CustomException("JSON中没有绘制信息");
        }

        JSONObject stage = object.getJSONObject("stage");

        int width = stage.getIntValue("w");
        int height = stage.getIntValue("h");
        // 设备颜色
        String deviceColor = stage.getString("deviceColor");
        //  创建画布
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_BGR);
        //  创建画笔
        Graphics2D g2d = image.createGraphics();
        //  填充底色
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        //  读取图形信息
        List<EmbeddedRegion> templates = object.getObject("templateList", new TypeReference<List<EmbeddedRegion>>() {
        });

        templates = templates.stream().sorted(Comparator.comparingInt(EmbeddedRegion::getZOrder)).collect(Collectors.toList());

        String shapeType;
        for (EmbeddedRegion template : templates) {
            shapeType = template.getShapeClass();
            // 矩形
            if ("rect".equalsIgnoreCase(shapeType)) {
                ImageBackendingUtils.shapeDraw(image, template);
                continue;
            }
            // 文本
            if ("text".equalsIgnoreCase(shapeType)) {
                ImageBackendingUtils.textDraw(image, template);
                continue;
            }
            // 静态条形码
            if ("barcode".equalsIgnoreCase(shapeType)) {
                template.setText("http://www.xl-scan.cn/");
                EptBarCode eptBarCode = JSON.parseObject(template.getJsonBarcode().toJSONString(), EptBarCode.class);
                eptBarCode.setWidth(template.getWidth());
                eptBarCode.setHeight(template.getHeight());
                BufferedImage barCode = drawBarCode(eptBarCode);
                g2d.drawImage(barCode, template.getOffsetX(), template.getOffsetY(), null);
                continue;
            }
            //  静态二维码
            if ("qrcode".equalsIgnoreCase(shapeType)) {
                template.setText("http://www.xl-scan.cn/");
                EptQrCode eptQrCode = JSON.parseObject(template.getJsonQrcode().toJSONString(), EptQrCode.class);
                eptQrCode.setSize(template.getWidth());
                BufferedImage qrCode = drawQRCode(eptQrCode);
                g2d.drawImage(qrCode, template.getOffsetX(), template.getOffsetY(), null);
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(shapeType)) {
                //  base64转字节
                BufferedImage read = drawImageByBase64(template.getBase64());
                if (read == null) continue;

                //  图片分层
                BufferedImage buffered = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_BGR);
                if ("黑白红".equals(deviceColor)) {
                    floydSteinberg(read, buffered, PALETTE_BWR);
                } else {
                    floydSteinberg(read, buffered, "黑白黄".equals(deviceColor) ? PALETTE_BWY : PALETTE_BW);
                }

                //缩放图片
                Image img = buffered.getScaledInstance(template.getWidth(), template.getHeight(), Image.SCALE_SMOOTH);
                //  将图片绘制到画布中
                g2d.drawImage(img, template.getOffsetX(), template.getOffsetY(), null);
            }
        }

        if (dynamic) {
            List<EmbeddedRegion> collect = templates.stream().filter(t -> "d-text".equalsIgnoreCase(t.getShapeClass()) || "d-qrcode".equalsIgnoreCase(t.getShapeClass()) || "d-barcode".equalsIgnoreCase(t.getShapeClass())).collect(Collectors.toList());
            json2image(collect, new HashMap<>(), image);
        }

        // 释放画笔
        g2d.dispose();
        return image;
    }


    /**
     * @param image  图片信息
     * @param type   图片类型
     * @param degree 翻转度数
     * @return 图片访问路径
     */
    public static String imageToUrl(BufferedImage image, String type, String ip, int degree, String name) {
        type = StrUtil.isEmpty(type) ? IMAGE_FORMAT : type;
        String pre = VanvConfig.getProfile();

        StringBuilder builder = new StringBuilder();
        try {
            // 翻转
            image = (BufferedImage) ImgUtil.rotate(image, degree);
            // 抖动处理
            floydSteinberg(image, image, PALETTE_BWR);
            //  黑白
            BufferedImage bw = extractImagePixels(image, 1);
            //  红白
            BufferedImage rw = extractImagePixels(image, 2);
            // 文件目录
            String dir = String.format("%s/%s/", VanvConfig.getUploadPath(), DateUtils.datePath());
            FileUtil.mkdir(dir);

            // 文件名
            String firstName = name == null ? IdUtil.fastUUID() : name;
            for (int i = 0; i < 2; i++) {
                String fileName = String.format("%s_%d.%s", firstName, i + 1, type);
                File file = FileUtil.touch(dir, fileName);
                ImageIO.write(i == 0 ? bw : rw, type, file);
                builder.append(ip).append(Constants.RESOURCE_PREFIX).append(dir.replace(pre, "")).append(fileName).append("#");
            }
            // 移除末尾的#号
            return builder.substring(0, builder.length() - 1);

        } catch (IOException e) {
            throw new CustomException("图片写入拆分错误");
        }
    }


    /**
     * @param image 图片信息
     * @return
     * @Description 保存图片
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static String imageToUrl(BufferedImage image) throws IOException {
        String datePath = DateUtils.datePath();
        String url = String.format("/upload/%s/%s.bmp", datePath, IdUtil.fastUUID());
        // 创建目录
        FileUtil.mkdir(String.format("%s/%s", VanvConfig.getUploadPath(), datePath));
        ImageIO.write(image, "bmp", new File(String.format("%s%s", VanvConfig.getProfile(), url)));
        return String.format("/profile%s", url);
    }

}
