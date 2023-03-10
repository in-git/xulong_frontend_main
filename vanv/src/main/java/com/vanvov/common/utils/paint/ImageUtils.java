package com.vanvov.common.utils.paint;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.template.json.EptBarCode;
import com.vanvov.modules.template.json.EptElement;
import com.vanvov.modules.template.json.EptQrCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/4 下午11:26
 * @description: 绘图工具
 */
public final class ImageUtils {
    private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);
    /**
     * 默认字体
     */
    public final static String DEFAULT_TEXT_FONT_FAMILY = "微软雅黑";
    /**
     * 系统已知的字体
     */
    public static volatile Set<String> sysFonts;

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
     * 绘制透明背景画布
     *
     * @param width  宽度
     * @param height 高度
     */
    public static BufferedImage createAlphaBufferImage(int width, int height) {
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 转换透明背景
        buffer = g2d.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        // 释放画笔
        g2d.dispose();
        return buffer;
    }

    /**
     * 绘制白底画布
     *
     * @param width   画布宽度
     * @param height  画布高度
     * @param rgbType 画布颜色
     */
    public static BufferedImage createWhiteBufferImage(int width, int height, int rgbType) {
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, rgbType);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 背景色
        g2d.setColor(Color.WHITE);
        // 填充画布
        g2d.fillRect(0, 0, width, height);
        // 释放画笔
        g2d.dispose();
        return buffer;
    }

    /**
     * 绘制白底画布
     *
     * @param width  画布宽度
     * @param height 画布高度
     */
    public static BufferedImage createWhiteBufferImage(int width, int height) {
        return createWhiteBufferImage(width, height, BufferedImage.TYPE_INT_RGB);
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
     * 绘制形状
     *
     * @param element 图形参数
     */
    public static BufferedImage drawShape(EptElement element) {
        // 宽度
        int width = element.getWidth();
        // 高度
        int height = element.getHeight();
        // 背景色
        Color bgColor = str2color(element.getBgColor());
        // 边框颜色
        Color color = str2color(element.getBorderColor());
        // 圆角
        int radius = 0;
        // 透明背景绘制对象
        BufferedImage buffer = createAlphaBufferImage(width, height);
        Graphics2D g2d = buffer.createGraphics();
        // 设置画笔
        g2d.setStroke(new BasicStroke(.01f));
        // 设置前景色
        g2d.setColor(bgColor);
        // 形状
        String type = element.getType();
        // 矩形
        if ("rect".equalsIgnoreCase(type)) {
            // 填充背景
            g2d.fillRoundRect(0, 0, width, height, radius, radius);
            // 描边
            if (element.isHasBorder()) {
                g2d.setColor(color);
                g2d.drawRoundRect(0, 0, width - 1, height - 1, radius, radius);
            }
        }
        // 释放绘制对象
        g2d.dispose();
        return buffer;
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
        QRCodeFullWriter qrCodeWriter = new QRCodeFullWriter();
        // 二维码参数
        Map<EncodeHintType, Object> hints = new HashMap<>();
        // 编码
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8);
        // 容错等级
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        // 边距
        hints.put(EncodeHintType.MARGIN, margin);
        // 设置参数
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        // 前景色、背景色
        MatrixToImageConfig matrixToImgCfg = new MatrixToImageConfig(qrColor.getRGB(), bgColor.getRGB());
        // 缩放二维码
        return imageScale(MatrixToImageWriter.toBufferedImage(bitMatrix, matrixToImgCfg), width, height, Image.SCALE_DEFAULT);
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
        // 缩放条码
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
     * 横坐标偏移量
     *
     * @param flex   对齐方式
     * @param width  宽度
     * @param tWidth 文本宽度
     */
    private static int offsetX(String flex, int width, int tWidth) {
        // 居左
        int offsetX = 0;
        // 计算偏移量
        switch (flex) {
            // 居中
            case "flex-w":
            case "flex-s":
            case "flex-x":
                offsetX = (width - tWidth) / 2;
                break;
            // 右对齐
            case "flex-e":
            case "flex-d":
            case "flex-c":
                offsetX = width - tWidth;
        }
        return offsetX;
    }

    /**
     * @param element 文本组件信息
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static BufferedImage drawText(EptElement element) {
        // 换行符替换成空格,多个空白字符替换成单个空格并去除前后空格
        String text = Optional.ofNullable(element.getText()).map(t -> t.replace("\n", "").replaceAll("\\s{2,}", " ").strip()).orElse("");
        // 无内容
        if (StringUtils.isBlank(text)) return null;
        // 默认12像素
        int fontSize = Optional.ofNullable(element.getFontSize()).filter(StrUtils::isInteger).map(Integer::parseInt).orElse(12);
        // 组件宽度,最小一个字符宽度,描边是增加2个边框像素
        int width = Math.max(element.getWidth(), fontSize);
        // 组件高度,最小一个字符高度,描边是增加2个边框像素
        int height = Math.max(element.getHeight(), fontSize);
        // 常规或粗体
        int fontStyle = element.isBold() ? Font.BOLD : Font.PLAIN;
        // 斜体
        if ("italic".equalsIgnoreCase(element.getFontStyle())) {
            fontStyle = Font.ITALIC;
        }
        // 设置背景色
        Color bgColor = str2color(element.getBgColor());
        // 字体颜色
        Color color = str2color(element.getTextColor());
        // 字体
        String family = element.getFontFamily();
        // 设置渲染字体
        Font font = new Font(sysFonts.contains(family) ? family : DEFAULT_TEXT_FONT_FAMILY, fontStyle, fontSize);

        Map attr = font.getAttributes();
        String decoration = Optional.ofNullable(element.getDecoration()).orElse("");
        if (decoration.startsWith("underline")) {
            attr.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        }
        if ("line-through".equalsIgnoreCase(decoration)) {
            attr.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
        }
        font = font.deriveFont(attr);

        String flex = element.getPosition();

        // 创建画布
        BufferedImage image = createAlphaBufferImage(width, height);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(bgColor);
        // 填充背景色
        g2d.fillRect(0, 0, width, height);
        // 设置字体颜色
        g2d.setColor(color);

        FontMetrics metrics = g2d.getFontMetrics(font);
        int tWidth = metrics.stringWidth(text);
        // 不换行
        if (tWidth <= width) {
            // 默认中对齐
            int vAlign = JLabel.CENTER;
            switch (flex) {
                // 上对齐
                case "flex-q":
                case "flex-w":
                case "flex-e":
                    vAlign = JLabel.TOP;
                    break;
                // 下对齐
                case "flex-z":
                case "flex-x":
                case "flex-c":
                    vAlign = JLabel.BOTTOM;
            }
            JLabel label = new JLabel();
            label.setOpaque(true);
            label.setForeground(color);
            label.setBackground(bgColor);
            label.setText(text);
            label.setSize(new Dimension(tWidth, height));
            label.setFont(font);
            // 默认居左
            label.setHorizontalAlignment(JLabel.LEFT);
            label.setVerticalAlignment(vAlign);
            // 组件大小
            BufferedImage t = new BufferedImage(tWidth, height, BufferedImage.TYPE_INT_ARGB);
            label.paint(t.createGraphics());
            g2d.drawImage(t, offsetX(flex, width, tWidth), 0, null);
        } else {
            JTextArea jText = new JTextArea();
            jText.setOpaque(true);
            jText.setBackground(bgColor);
            jText.setForeground(color);
            jText.setFont(font);

            int offsetX, tHeight, row = 0, tSize = 0;
            int length = text.length();

            for (int i = 0; i < length; i++) {
                int size = metrics.charWidth(text.charAt(i));
                // 最后的位置
                int skip = i;
                // 单字节或非空格且不是最后的字符并且非控制符
                if (text.charAt(i) > 0x20 && i + 1 < length && text.charAt(i + 1) < 0x80) {
                    // 后续字符宽度
                    for (int j = i + 1; j < length; j++) {
                        skip = Math.min(j + 1, length - 1);
                        // 非空格
                        if (text.charAt(j) == 0x20) {
                            break;
                        }
                        size += metrics.charWidth(text.charAt(j));
                    }
                }
                // 换行
                if (tSize + size > width) {
                    row++;
                    tSize = i == skip ? 0 : size;
                    continue;
                }
                tSize += size;
                i = skip;
                if (i == length - 1) row++;

            }
            // 文本高度
            tHeight = row * metrics.getHeight();
            // 去除前后空格，将多个空白字符换成空格
            text = text.strip().replaceAll("\\s{2,}", " ");
            jText.setSize(new Dimension(width, tHeight));
            jText.setText(text);
            jText.setLineWrap(true);
            jText.setWrapStyleWord(true);

            BufferedImage t = new BufferedImage(width, tHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = t.createGraphics();
            jText.paint(graphics);

            graphics.dispose();
            if (row <= 1) {
                offsetX = offsetX(flex, width, metrics.stringWidth(text));
            } else {
                offsetX = 0;
            }
            // 中对齐
            int offsetY = (height - tHeight) / 2;
            // 计算纵轴偏移量
            switch (flex) {
                // 上对齐
                case "flex-q":
                case "flex-w":
                case "flex-e":
                    offsetY = 0;
                    break;
                // 下对齐
                case "flex-z":
                case "flex-x":
                case "flex-c":
                    offsetY = height - tHeight;
            }
            g2d.drawImage(t, offsetX, offsetY, null);
        }
        if (element.isHasBorder()) {
            g2d.setColor(Color.BLACK);
            g2d.drawRect(0, 0, width - 1, height - 1);
        }
        g2d.dispose();
        return image;
    }


    /**
     * 缩放图片
     *
     * @param image     原图
     * @param width     缩放宽度
     * @param height    缩放高度
     * @param scaleType 缩放模式
     */
    public static BufferedImage imageScale(BufferedImage image, int width, int height, int scaleType) {
        if (image == null || (image.getWidth() == width && image.getHeight() == height)) return image;
        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Image scale = image.getScaledInstance(width, height, scaleType);
        Graphics2D g2d = cache.createGraphics();
        // 填充背景色
        g2d.setBackground(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        // 绘制缩放的图像
        g2d.drawImage(scale, 0, 0, null);
        g2d.dispose();
        log.info("[SCALE] complete! w: {} -> {}    h: {} -> {}", image.getWidth(), width, image.getHeight(), height);
        return cache;
    }

    /**
     * 缩放图片
     *
     * @param image  原图
     * @param width  缩放宽度
     * @param height 缩放高度
     */
    public static BufferedImage imageScale(BufferedImage image, int width, int height) {
        return imageScale(image, width, height, Image.SCALE_SMOOTH);
    }

    /**
     * @param src 图片
     */
    public static BufferedImage readImageSrc(String src, final int maxSize) {
        if (StringUtils.isBlank(src)) throw new CustomException("image: data not be null!");
        try {
            BufferedImage image;
            if (src.startsWith(Constants.HTTP) || src.startsWith(Constants.HTTPS)) {
                image = ImageIO.read(new URL(src));
            } else {
                src = src.startsWith("data:image") ? src.substring(src.indexOf(",") + 1) : src;
                byte[] bytes = Base64.getDecoder().decode(src);
                if (src.length() == 0) throw new CustomException("bytes size is zero!");
                image = ImageIO.read(new ByteArrayInputStream(bytes));
            }
            return Optional.ofNullable(image).map(t -> {
                int width = t.getWidth();
                int height = t.getHeight();
                if (width > maxSize || height > maxSize) {
                    float rate = Math.max(width / (float) maxSize, height / (float) maxSize);
                    log.info("[READ IMAGE SRC]image scale {}", rate);
                    return imageScale(image, (int) (width * rate), (int) (height * rate));
                }
                return t;
            }).orElse(null);
        } catch (IOException e) {
            throw new CustomException("image: read data error!", e);
        }
    }
}