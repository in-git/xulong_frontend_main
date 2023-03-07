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
     * @param width   宽度
     * @param height  高度
     * @param rgbType 颜色面板
     */
    public static BufferedImage createAlphaBufferImage(int width, int height, int rgbType) {
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, rgbType);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 转换透明背景
        buffer = g2d.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        // 释放画笔
        g2d.dispose();
        return buffer;
    }

    public static BufferedImage createAlphaBufferImage(int width, int height) {
        return createAlphaBufferImage(width, height, BufferedImage.TYPE_INT_RGB);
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
        // 缩放二维码
        return imageScale(MatrixToImageWriter.toBufferedImage(bitMatrix, imageConfig), width, height, Image.SCALE_DEFAULT);
    }

    /**
     * @param json 条码属性
     */
    public static BufferedImage drawBarCode(@NotNull(message = "bar_code json unable null") EptBarCode json) throws WriterException {
        String barText = Optional.ofNullable(json.getBarText()).filter(t -> Pattern.compile("\\w+").matcher(t).matches()).orElse("D0C0");
        return drawBarCode(barText, json.getWidth(), json.getHeight(), json.getMargin(), str2color(json.getLineColor()), str2color(json.getBgColor()));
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
        //g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // 消除画图锯
        //g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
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
    public static BufferedImage drawText(EptElement element) {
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