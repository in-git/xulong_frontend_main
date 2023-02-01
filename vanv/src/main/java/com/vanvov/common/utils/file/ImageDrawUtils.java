package com.vanvov.common.utils.file;

import cn.hutool.core.img.ImgUtil;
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
import com.google.zxing.qrcode.decoder.Version;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.template.json.*;
import com.vanvov.modules.v2.common.utils.FileUtils;
import com.vanvov.modules.v2.common.utils.StrUtils;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.charset.StandardCharsets;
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
public class ImageDrawUtils {
    private static final Logger log = LoggerFactory.getLogger(ImageDrawUtils.class);
    /**
     * 图片格式
     */
    public final static String IMAGE_FORMAT = "bmp";
    /**
     * 默认字体
     */
    public final static String DEFAULT_TEXT_FONT_FAMILY = "微软雅黑";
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
     * 系统已知的字体
     */
    public static volatile Set<String> sysFonts;
    /**
     * 控制二维码绘制
     */
    public static volatile boolean rewrite = true;

    /**
     * 初始化系统字体列表
     */
    public static void initSysFonts() {
        // 缓存系统中的字体
        if (sysFonts == null) {
            synchronized (ImageDrawUtils.class) {
                if (sysFonts == null) {
                    // 系统环境
                    GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
                    // 系统字体
                    sysFonts = Arrays.stream(environment.getAvailableFontFamilyNames()).collect(Collectors.toSet());
                }
            }
        }
    }

    /**
     * @param color 颜色
     * @return 设备类型
     */
    public static int targetPalette(String color) {

        if ("黑白红".equals(color)) return PALETTE_BWR;

        if ("黑白黄".equals(color)) return PALETTE_BWY;

        return PALETTE_BW;
    }

    /**
     * 二值化颜色类
     *
     * @author duxuefu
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
     * @param color   颜色
     * @param palette 查找颜色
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
    private static BufferedImage extractImagePixels(BufferedImage image, int type) {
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
            return new Color(0, 0, 0, 0);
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
     * 绘制透明背景
     *
     * @param width  宽度
     * @param height 高度
     */
    public static BufferedImage createAlphaBufferImage(int width, int height) {
        // 创建图片
        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // 获取绘制对象
        Graphics2D g2d = buffer.createGraphics();
        // 转换透明背景
        buffer = g2d.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        // 释放绘制对象
        g2d.dispose();
        return buffer;
    }

    /**
     * 绘制形状
     *
     * @param element 图形参数
     */
    private static BufferedImage drawShape(EptElement element) {
        // 宽度
        int width = element.getWidth();
        // 高度
        int height = element.getHeight();
        // 透明底色画板
        BufferedImage shape = createAlphaBufferImage(width, height);
        // 背景色
        Color bgColor = str2color(element.getBgColor());
        // 边框宽度
        int borderWidth = element.getBorderWidth();
        // 边框颜色
        Color borderColor = str2color(element.getBorderColor());
        // 圆角
        int radius = element.getBorderRadius();
        // 描边
        BasicStroke stroke = new BasicStroke(borderWidth);
        // 绘制对象
        Graphics2D g2d = shape.createGraphics();
        // 设置填充色
        g2d.setColor(bgColor);
        // 形状
        String type = element.getType();
        // 矩形
        if ("rect".equalsIgnoreCase(type)) {
            // 填充背景色
            g2d.fillRoundRect(0, 0, width, height, radius, radius);
            if (element.isHasBorder()) {
                g2d.setColor(borderColor);
                g2d.setStroke(stroke);
                g2d.drawRoundRect(0, 0, width - borderWidth, height - borderWidth, radius, radius);
            }
        }
        // 释放绘制对象
        g2d.dispose();

        return shape;
    }

    /**
     * @see com.google.zxing.qrcode.encoder.Encoder
     */
    public static Version chooseVersion(int numInputBits, ErrorCorrectionLevel ecLevel) throws WriterException {
        // In the following comments, we use numbers of Version 7-H.
        for (int versionNum = 1; versionNum <= 40; versionNum++) {
            Version version = Version.getVersionForNumber(versionNum);
            // numBytes = 196
            int numBytes = version.getTotalCodewords();
            // getNumECBytes = 130
            Version.ECBlocks ecBlocks = version.getECBlocksForLevel(ecLevel);
            int numEcBytes = ecBlocks.getTotalECCodewords();
            // getNumDataBytes = 196 - 130 = 66
            int numDataBytes = numBytes - numEcBytes;
            int totalInputBytes = (numInputBits + 7) / 8;
            if (numDataBytes >= totalInputBytes) {
                // hack 逻辑，优先选择 37*37 74*74 的版本
                if (versionNum <= 5) {
                    return Version.getVersionForNumber(5);
                }
                if (versionNum <= 14) {
                    return Version.getVersionForNumber(14);
                }
                return version;
            }
        }
        throw new WriterException("Data too big");
    }

    /**
     * 动态修改二维码绘制点阵版本
     */
    private static void qrcodeVersionChooseHack() throws Exception {
        if (rewrite) {
            synchronized (ImageDrawUtils.class) {
                if (rewrite) {
                    ClassPool pool = ClassPool.getDefault();
                    CtClass ctClass = pool.get("com.google.zxing.qrcode.encoder.Encoder");

                    CtMethod cm = ctClass.getDeclaredMethod("chooseVersion");
                    ctClass.removeMethod(cm);
                    String method = "   private static com.google.zxing.qrcode.decoder.Version chooseVersion(int numInputBits, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel ecLevel) throws com.google.zxing.WriterException {\n" + "       return com.vanvov.common.utils.file.ImageDrawUtils.chooseVersion(numInputBits,ecLevel);" + "   }";
                    CtMethod make = CtMethod.make(method, ctClass);
                    ctClass.addMethod(make);

                    ctClass.toClass();
                    rewrite = false;
                }
            }
        }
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
        // 二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 编码
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8);
        // 容错等级
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        // 边距
        hints.put(EncodeHintType.MARGIN, margin);

        try {
            qrcodeVersionChooseHack();
        } catch (Exception e) {
            throw new CustomException("qrcodeVersionChooseHack error ", e);
        }
        // 设置参数
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        // 前景色、背景色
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
        // 条码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 编码
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8);
        // 边距
        hints.put(EncodeHintType.MARGIN, margin);
        // 设置参数
        BitMatrix bitMatrix = writer.encode(context, BarcodeFormat.CODE_128, width, height, hints);
        // 前景色、背景色
        MatrixToImageConfig imageConfig = new MatrixToImageConfig(barColor.getRGB(), bgColor.getRGB());

        return MatrixToImageWriter.toBufferedImage(bitMatrix, imageConfig);
    }

    /**
     * @param json 条码属性
     */
    public static BufferedImage drawBarCode(@NotNull(message = "bar_code json unable null") EptBarCode json) throws WriterException {
        String barText = Optional.ofNullable(json.getBarText()).filter(t -> Pattern.compile("\\w+").matcher(t).matches()).orElse("D0C0");
        return drawBarCode(barText, json.getWidth(), json.getHeight(), json.getMargin(), str2color(json.getLineColor()), str2color(json.getBgColor()));
    }

    /**
     * Image转BufferedImage
     *
     * @param image Image对象
     */
    private static BufferedImage imageTobufferedImage(Image image) {
        if (image instanceof BufferedImage) return (BufferedImage) image;

        int width = image.getWidth(null);
        int height = image.getHeight(null);
        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = cache.createGraphics();
        g2d.setBackground(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        return cache;
    }

    /**
     * 抖动并缩放图片
     *
     * @param read        待处理的图片
     * @param width       缩放后的宽度
     * @param height      缩放后的高度
     * @param deviceColor 抖动颜色
     * @param maxWidth    图片最大宽/高
     */
    private static BufferedImage floydScaledImage(BufferedImage read, int width, int height, String deviceColor, int maxWidth) throws IOException {
        if (read == null) return null;
        long t1 = System.currentTimeMillis();
        int readWidth = read.getWidth();
        int readHeight = read.getHeight();
        BufferedImage source;
        // 对于过大的图片进行缩小
        if (readWidth > maxWidth || readHeight > maxWidth) {
            float scale = maxWidth / (float) (Math.min(readWidth, readHeight));
            Image image = read.getScaledInstance((int) (readWidth * scale), (int) (readHeight * scale), Image.SCALE_SMOOTH);
            source = imageTobufferedImage(image);
        } else {
            source = read;
        }
        // 抖动
        BufferedImage buffer = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        floydSteinberg(source, buffer, targetPalette(deviceColor));
        log.info("抖动耗时:{} w:{} h:{}", System.currentTimeMillis() - t1, source.getWidth(), source.getHeight());
        // 缩放
        Image scaled = buffer.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return imageTobufferedImage(scaled);
    }

    /**
     * @param element     图像信息
     * @param deviceColor 抖动颜色
     * @param maxWidth    图片最大宽/高
     */
    private static BufferedImage drawBase64Image(EptElement element, String deviceColor, int maxWidth) {
        try {
            byte[] bytes = baseStr2bytes(element.getImg());
            if (bytes.length == 0) return null;
            // 原图
            BufferedImage read = ImageIO.read(new ByteArrayInputStream(bytes));
            return floydScaledImage(read, element.getWidth(), element.getHeight(), deviceColor, maxWidth);
        } catch (IOException e) {
            log.error("base64 can't to image:", e);
            return null;
        }
    }

    /**
     * @param element     图像信息
     * @param deviceColor 抖动颜色
     * @param maxWidth    图片最大宽/高
     */
    private static BufferedImage drawRemoteImage(EptElement element, String deviceColor, int maxWidth) {
        String img = element.getImg();
        if (StringUtils.isNotBlank(img) && (img.startsWith(Constants.HTTP) || img.startsWith(Constants.HTTPS))) {
            try {
                BufferedImage read = ImageIO.read(new URL(img));
                return floydScaledImage(read, element.getWidth(), element.getHeight(), deviceColor, maxWidth);
            } catch (IOException e) {
                log.error("remote image can't be parse:" + img, e);
                return null;
            }
        }
        return null;
    }

    /**
     * @param g2d        绘制对象
     * @param attr       文本属性
     * @param font       字体
     * @param textColor  文本颜色
     * @param bgColor    背景色
     * @param decoration 划线
     * @param offsetX    横坐标偏移量
     * @param offsetY    纵坐标偏移量
     */
    private static void drawText(Graphics2D g2d, AttributedString attr, Font font, Color textColor, Color bgColor, String decoration, int offsetX, int offsetY) {
        attr.addAttribute(TextAttribute.FONT, font);
        attr.addAttribute(TextAttribute.FOREGROUND, textColor);
        attr.addAttribute(TextAttribute.BACKGROUND, bgColor);

        if ("underline".equalsIgnoreCase(decoration)) {
            attr.addAttribute(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        }
        if ("line-through".equalsIgnoreCase(decoration)) {
            attr.addAttribute(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
        }
        // 消除文字锯齿
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // 消除画图锯
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
        // 绘制文本
        g2d.drawString(attr.getIterator(), offsetX, offsetY);
    }

    /**
     * 横坐标偏移量计算
     *
     * @param flex   对齐方式
     * @param width  宽度
     * @param tWidth 文本宽度
     */
    private static int offsetX(String flex, int width, int tWidth) {
        switch (flex) {
            // 左对齐
            case "flex-q":
            case "flex-a":
            case "flex-z":
                return 0;
            // 中对齐
            case "flex-w":
            case "flex-s":
            case "flex-x":
                return (width - tWidth) / 2;
            // 右对齐
            default:
                return width - tWidth;
        }
    }

    /**
     * 纵坐标偏移量计算
     *
     * @param flex     对齐方式
     * @param height   高度
     * @param fontSize 字体大小
     */
    private static int offsetY(String flex, int height, int fontSize) {
        switch (flex) {
            // 上对齐
            case "flex-q":
            case "flex-w":
            case "flex-e":
                return fontSize + 1;
            // 中对齐
            case "flex-a":
            case "flex-s":
            case "flex-d":
                return (height + fontSize) / 2;
            // 下对齐
            default:
                return height - 1;
        }
    }

    /**
     * @param flex 纵向对齐方式
     * @return 0上 1中 2下
     */
    private static int flexY(String flex) {
        switch (flex) {
            // 上对齐
            case "flex-q":
            case "flex-w":
            case "flex-e":
                return 0;
            // 中对齐
            case "flex-z":
            case "flex-x":
            case "flex-c":
                return 2;
            // 下对齐
            default:
                return 1;
        }
    }

    /**
     * @param element 文本组件信息
     * @link <a href="https://www.jianshu.com/p/9c6e86672618">...</a>
     */
    private static BufferedImage drawText(EptElement element) {
        if (StringUtils.isBlank(element.getText())) return null;
        // 文本内容
        String text = element.getText();
        // 文本颜色
        Color textColor = str2color(element.getTextColor());
        // 背景色
        Color bgColor = str2color(element.getBgColor());
        // 默认12像素
        int fontSize = Optional.ofNullable(element.getFontSize()).filter(StrUtils::isInteger).map(Integer::parseInt).orElse(12);
        // 画布宽度，最小一个字符宽度
        int width = Math.max(element.getWidth(), fontSize);
        // 画布高度，最小一个字符高度
        int height = Math.max(element.getHeight(), fontSize);
        // 透明画布
        BufferedImage buffer = createAlphaBufferImage(width, height);
        // 常规或粗体
        int fontStyle = element.isBold() ? Font.BOLD : Font.PLAIN;
        // 斜体
        if ("italic".equalsIgnoreCase(element.getFontStyle())) {
            fontStyle = Font.ITALIC;
        }
        // 九宫格对齐方式【qwe|asd|zxc]
        String flex = element.getPosition();
        // 中划线/下划线
        String line = element.getDecoration();
        // 字体
        String family = element.getFontFamily();
        // 设置渲染字体
        Font font = new Font(sysFonts.contains(family) ? family : DEFAULT_TEXT_FONT_FAMILY, fontStyle, fontSize);
        Graphics2D g2d = buffer.createGraphics();
        // 设置背景色
        g2d.setColor(bgColor);
        // 填充背景色
        g2d.fillRect(0, 0, width, height);
        // 度量字体
        FontMetrics metrics = g2d.getFontMetrics(font);
        // 字符串总宽度
        int tWidth = metrics.stringWidth(text);
        // 绘制偏移量
        int offsetX, offsetY;
        // 在画布范围内或不换行
        if (tWidth <= width || !element.isWrap()) {
            AttributedString attr = new AttributedString(text);
            // 横轴偏移量
            offsetX = offsetX(flex, width, tWidth);
            // 纵轴偏移量
            offsetY = offsetY(flex, height, fontSize);
            // 绘制文本
            drawText(g2d, attr, font, textColor, bgColor, line, offsetX, offsetY);

            g2d.dispose();

            return buffer;
        }
        // 换行绘制
        int tSize = 0, index = 0;
        // 换行全部左对齐
        offsetX = 0;
        List<String> stringList = new ArrayList<>();
        // 文本换行计算
        for (int i = 0; i < text.length(); i++) {
            // 默认字间距 + 字符宽度(单字节算半个字符)
            int cacheSize = 1 + ((text.charAt(i) < 0x80) ? fontSize / 2 : fontSize);
            tSize += cacheSize;
            if (tSize < width) {
                if ((i + 1) != text.length()) continue;
                // 最后一行
                stringList.add(text.substring(index));
            }
            // 换行
            if (tSize >= width) {
                stringList.add(text.substring(index, i + (tSize > width ? 0 : 1)));
                index = i + (tSize > width ? 0 : 1);
                tSize = cacheSize;
            }
        }
        // 总行数
        int size = stringList.size();
        // 对齐方式
        int flexY = flexY(flex);
        // 中对齐
        if (flexY == 1) {
            // fixme 缺少间距与行间距
            // 中间位置
            int offset = offsetY(flex, height, fontSize);
            float center = size / 2f;
            for (int i = 0; i < size; i++) {
                AttributedString attr = new AttributedString(stringList.get(i));
                offsetY = offset - (int) ((center - i) * fontSize);
                drawText(g2d, attr, font, textColor, bgColor, line, offsetX, offsetY);
            }
        } else {
            for (int i = 0; i < size; i++) {
                AttributedString attr = new AttributedString(stringList.get(flexY == 0 ? i : (size - 1 - i)));
                offsetY = offsetY(flex, height, fontSize) + ((flexY == 0 ? i : -i) * fontSize);
                drawText(g2d, attr, font, textColor, bgColor, line, offsetX, offsetY);
            }
        }

        g2d.dispose();

        return buffer;
    }

    /**
     * 绘制子元素
     *
     * @param elements 待绘制的元素
     * @return 绘制后的数据字节
     */
    private static List<EptTemplateBytes> drawElements(List<EptElement> elements, String deviceColor, int maxWidth) throws WriterException {
        List<EptTemplateBytes> eptTemplateBytes = new ArrayList<>();
        for (EptElement element : elements) {
            // 支持绘制的图形
            String type = element.getType();
            // 文本
            if ("text".equalsIgnoreCase(type) || "d-text".equalsIgnoreCase(type)) {
                if (element.getText() == null || element.getText().length() == 0) continue;
                BufferedImage image = drawText(element);
                eptTemplateBytes.add(new EptTemplateBytes(element, image));
                continue;
            }
            // 条码
            if ("barcode".equalsIgnoreCase(type) || ("d-barcode".equalsIgnoreCase(type))) {
                if (element.getBarCode() == null) continue;
                EptBarCode eptBarCode = element.getBarCode();
                eptBarCode.setWidth(element.getWidth());
                eptBarCode.setHeight(element.getHeight());

                BufferedImage barCode = drawBarCode(eptBarCode);
                eptTemplateBytes.add(new EptTemplateBytes(element, barCode));
                continue;
            }
            // 二维码
            if (("qrcode".equalsIgnoreCase(type) || ("d-qrcode".equalsIgnoreCase(type)))) {
                if (element.getQrCode() == null) continue;
                EptQrCode eptQrCode = element.getQrCode();
                eptQrCode.setSize(element.getWidth());

                BufferedImage qrCode = drawQRCode(eptQrCode);
                eptTemplateBytes.add(new EptTemplateBytes(element, qrCode));
                continue;
            }
            // 矩形
            if ("rect".equalsIgnoreCase(type)) {
                BufferedImage shape = drawShape(element);
                eptTemplateBytes.add(new EptTemplateBytes(element, shape));
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(type)) {
                BufferedImage image = drawBase64Image(element, deviceColor, maxWidth);
                eptTemplateBytes.add(new EptTemplateBytes(element, image));
                continue;
            }
            // 动态图片
            if ("d-image".equalsIgnoreCase(type)) {
                BufferedImage image = drawRemoteImage(element, deviceColor, maxWidth);
                eptTemplateBytes.add(new EptTemplateBytes(element, image));
            }
        }
        return eptTemplateBytes.stream().filter(t -> t.getBuffer() != null).collect(Collectors.toList());
    }

    /**
     * 将图形绘制到画布中
     *
     * @param buffer        画布
     * @param templateBytes 绘制图形
     */
    public static void drawBytesToCanvas(BufferedImage buffer, List<EptTemplateBytes> templateBytes) {
        Graphics2D g2d = buffer.createGraphics();
        // 按图层排序在绘制，防止错位
        templateBytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> g2d.drawImage(t.getBuffer(), t.getX(), t.getY(), null));
        // 关闭绘制对象
        g2d.dispose();
    }

    /**
     * @param bytes         画布数据
     * @param templateBytes 绘制图形
     */
    public static BufferedImage drawBytesToCanvas(byte[] bytes, List<EptTemplateBytes> templateBytes) throws IOException {
        try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
            BufferedImage buffer = ImageIO.read(input);
            drawBytesToCanvas(buffer, templateBytes);
            return buffer;
        }
    }

    /**
     * 绘制画布
     *
     * @param width  画布宽度
     * @param height 画布高度
     */
    public static BufferedImage drawCanvas(int width, int height) {
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 背景色
        g2d.setColor(Color.WHITE);
        // 矩形画布
        g2d.fillRect(0, 0, width, height);
        // 关闭绘制对象
        g2d.dispose();
        // 返回画布
        return buffer;
    }

    /**
     * 绘制动态部分
     *
     * @param elementList 绘制形状集合
     * @param canvas      模版属性
     * @param obj         填充数据
     */

    public static List<EptTemplateBytes> drawPrivateShape(List<EptElement> elementList, EptCanvas canvas, Map<String, Object> obj) throws WriterException {
        if (elementList == null) return Collections.emptyList();

        List<EptElement> list = new ArrayList<>();
        // 过滤出静态部分
        elementList.stream().filter(t -> {
            String type = t.getType();
            // 未设定的类型
            if (StringUtils.isBlank(type)) return false;
            // 绘制动态图形
            return type.startsWith("d-");
        }).forEach(t -> {
            EptElement element = CglibBeanCopierUtils.copyProperties(t, EptElement.class);
            String value = " ";
            String name = t.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            String type = t.getType();
            if ("d-barcode".equalsIgnoreCase(type)) {
                element.getBarCode().setBarText(value);
            } else if ("d-qrcode".equalsIgnoreCase(type)) {
                element.getQrCode().setContext(value);
            } else if ("d-image".equalsIgnoreCase(type)) {
                // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                Object photo = obj.get("goodsPhoto");
                element.setImg(photo == null ? null : String.valueOf(photo));
            } else {
                String text = t.getText();
                // 替换商品内容
                element.setText(text.replaceAll("\\{\\{.+}}", value));
            }
            list.add(element);
        });

        return drawElements(list, canvas.getDeviceColor(), canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight());
    }

    /**
     * 绘制静态部分
     *
     * @param elementList 绘制形状集合
     * @param canvas      模版属性
     */
    public static List<EptTemplateBytes> drawPubShape(List<EptElement> elementList, EptCanvas canvas) {
        if (elementList == null) return Collections.emptyList();

        // 过滤出静态部分
        elementList = elementList.stream().filter(t -> {
            String type = t.getType();
            // 未设定的类型
            if (StringUtils.isBlank(type)) return false;
            // 绘制静态图形
            return !type.startsWith("d-");
        }).collect(Collectors.toList());
        try {
            return drawElements(elementList, canvas.getDeviceColor(), canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight());
        } catch (WriterException e) {
            System.gc();
            throw new CustomException("json write to image error!", e);
        }
    }

    /**
     * @param json 模板数据
     */
    public static BufferedImage drawPreview(@NotNull(message = "template json not be null") EptTemplateJson json) {
        // 画布属性
        EptCanvas canvas = json.getStage();
        if (canvas == null) {
            throw new CustomException("stage not be null");
        }
        // 画布
        BufferedImage buffer = drawCanvas(canvas.getWidth(), canvas.getHeight());
        List<EptElement> elementList = Optional.ofNullable(json.getTemplateList()).orElse(Collections.emptyList());
        // 设备颜色
        String deviceColor = canvas.getDeviceColor();
        try {
            List<EptTemplateBytes> templateBytes = drawElements(elementList, deviceColor, canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight());
            if (templateBytes.size() == 0) {
                log.warn(canvas.getName() + " not canvas any shape");
            } else {
                drawBytesToCanvas(buffer, templateBytes);
            }
        } catch (WriterException e) {
            throw new CustomException("json write to image error!", e);
        } finally {
            System.gc();
        }
        return buffer;
    }

    /**
     * @param image    图片信息
     * @param colorStr 颜色
     * @param degree   翻转度数
     * @param name     文件名
     * @param path     文件路径
     * @param cropPath 截断路径
     * @return 图片访问路径
     */
    public static String[] extractImage2bit(BufferedImage image, String colorStr, int degree, Object name, String path, String cropPath) {
        // 翻转
        image = (BufferedImage) ImgUtil.rotate(image, degree);
        // 抖动处理再拆图
        int type = targetPalette(colorStr);
        floydSteinberg(image, image, type);
        String[] strings = new String[2];
        // 拆成两张图
        for (int i = 0; i < 2; i++) {
            BufferedImage cache = extractImagePixels(image, type * i + 1);
            String str = FileUtils.bufferImageToFile(path, String.format("%s_%d", name, i + 1), IMAGE_FORMAT, cache, cropPath);
            strings[i] = str;
            if (type == 0) {
                strings[i + 1] = str;
                break;
            }
        }
        return strings;
    }
}
