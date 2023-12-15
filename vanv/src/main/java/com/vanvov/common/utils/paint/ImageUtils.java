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
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptProperties;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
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
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/4 下午11:26
 * @description: 绘图工具
 */
public final class ImageUtils {
    private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);
    /**
     * 支持的字体
     */
    public static volatile Map<String, FontFile> mFonts;

    /**
     * 初始化系统字体列表
     */
    public static void initSysFonts() throws IOException, FontFormatException {
        if (mFonts == null) {
            synchronized (ImageDrawUtils.class) {
                mFonts = new ConcurrentHashMap<>();
                // 读取字体
                File dir = new File(VanvConfig.getFonts());
                if (!dir.exists() || !dir.isDirectory()) {
                    return;
                }
                File[] files = dir.listFiles();
                if (files == null) {
                    return;
                }
                for (File file : files) {
                    if (file.isFile()) {
                        Font font = Font.createFont(0, file);
                        String relativePath = FileUtils.relativePath(file.getPath(), VanvConfig.getProfile());
                        FontFile fontFile = new FontFile(relativePath, font);
                        mFonts.put(font.getFontName(), fontFile);
                    }
                }
            }
        }
    }

    /**
     * 更新字体列表
     */
    public static void resetFonts(String[] paths, boolean remove) throws IOException, FontFormatException {
        for (String path : paths) {
            File file = new File(VanvConfig.getProfile() + path);
            if (file.exists() && file.isFile()) {
                String format = FileUtils.suffixName(file);
                if ("ttf".equalsIgnoreCase(format) || "ttc".equalsIgnoreCase(format)) {
                    Font font = Font.createFont(0, file);
                    String relativePath = FileUtils.relativePath(file.getPath(), VanvConfig.getProfile());
                    FontFile fontFile = new FontFile(relativePath, font);
                    if (remove) {
                        mFonts.remove(font.getFontName());
                        log.info("DELETE font file: {} {}", file.getName(), file.delete());
                    } else {
                        mFonts.put(font.getFontName(), fontFile);
                    }
                }
            }
        }
    }

    /**
     * 创建透明画布
     *
     * @param width  宽度
     * @param height 高度
     */
    public static BufferedImage createAlphaBufferImage(int width, int height) {
        Graphics2D g2d = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB).createGraphics();
        BufferedImage image = g2d.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        g2d.dispose();
        return image;
    }

    /**
     * 绘制自定义颜色画布
     *
     * @param width   画布宽度
     * @param height  画布高度
     * @param rgbType 颜色索引
     * @param color   画布颜色
     */
    public static BufferedImage createBufferImage(int width, int height, int rgbType, Color color) {
        // 画布
        BufferedImage buffer = new BufferedImage(width, height, rgbType);
        // 画笔
        Graphics2D g2d = buffer.createGraphics();
        // 背景色
        g2d.setColor(color);
        // 填充画布
        g2d.fillRect(0, 0, width, height);
        // 释放画笔
        g2d.dispose();
        return buffer;
    }

    public static BufferedImage defaultBufferImage(int width, int height, Color color) {
        return createBufferImage(width, height, BufferedImage.TYPE_INT_RGB, color);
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
     * @param attribute 图形参数
     */
    public static BufferedImage drawShape(EptAttribute attribute) {
        // 宽度
        int width = attribute.getWidth();
        // 高度
        int height = attribute.getHeight();
        // 背景色
        Color bgColor = str2color(attribute.getBgColor());
        // 边框颜色
        Color color = str2color(attribute.getBorderColor());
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
        String type = attribute.getType();
        // 矩形
        if ("rect".equalsIgnoreCase(type)) {
            // 填充背景
            g2d.fillRoundRect(0, 0, width, height, radius, radius);
            // 描边
            if (attribute.isHasBorder()) {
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
     * @param attribute 二维码属性
     */
    public static BufferedImage drawQRCode(@NotNull(message = "template.data.qr.empty") EptAttribute attribute) throws WriterException {
        String context = attribute.getText();
        if (context == null || context.isEmpty()) return null;
        return drawQRCode(context, attribute.getWidth(), attribute.getHeight(), attribute.getMargin(), str2color(attribute.getTextColor()), str2color(attribute.getBgColor()));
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
     * @param attribute 条码属性
     */
    public static BufferedImage drawBarCode(@NotNull(message = "template.data.bar.empty") EptAttribute attribute) throws WriterException {
        String text = attribute.getText();
        if (text == null || text.isEmpty()) return null;
        if (!Pattern.compile("^[\\x00-\\xff]{0,120}").matcher(text).matches()) {
            log.error("输入的条码不符合规范 {}", text);
            return null;
        }
        return drawBarCode(text, attribute.getWidth(), attribute.getHeight(), attribute.getMargin(), str2color(attribute.getTextColor()), str2color(attribute.getBgColor()));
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
     * @param attribute 文本组件信息
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public synchronized static BufferedImage drawText(EptAttribute attribute) {
        // 换行类型
        String wrap = attribute.getWrap();
        // 不换行
        if ("false".equals(wrap)) wrap = "nowrap";
        // 内容
        String text = Optional.ofNullable(attribute.getText()).orElse("");
        // 原始格式所有字符都保留,其他格式去掉前后空白字符并将多个空白字符替换成单个空白字符
        if (!"pre".equals(wrap)) {
            text = text.strip().replace("\n", " ").replaceAll("(\\s){2,}", " ");
        }
        // 无内容
        if (StringUtils.isBlank(text)) return null;
        // 默认12像素
        int fontSize = Optional.ofNullable(attribute.getFontSize()).filter(StrUtils::isInteger).map(Integer::parseInt).orElse(12);
        // 组件宽度,最小一个字符宽度
        int width = Math.max(attribute.getWidth(), fontSize);
        // 组件高度,最小一个字符高度
        int height = Math.max(attribute.getHeight(), fontSize);
        // 常规或粗体
        int fontStyle = attribute.isBold() ? Font.BOLD : Font.PLAIN;
        // 斜体
        if ("italic".equalsIgnoreCase(attribute.getFontStyle())) {
            fontStyle = Font.ITALIC;
        }
        // 设置背景色
        Color bgColor = str2color(attribute.getBgColor());
        // 字体颜色
        Color color = str2color(attribute.getTextColor());
        // 字体
        String family = Optional.ofNullable(attribute.getFontFamily()).orElse("微软雅黑");
        // 设置渲染字体
        Font font;
        if (mFonts.containsKey(family)) {
            font = mFonts.get(family).getFont();
            font = font.deriveFont(fontStyle);
        } else {
            font = new Font(family, fontStyle, fontSize);
        }
        Map attr = font.getAttributes();
        attr.put(TextAttribute.SIZE, fontSize);
        String decoration = attribute.getDecoration() == null ? "" : attribute.getDecoration();
        if (decoration.startsWith("underline")) {
            attr.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        }
        if ("line-through".equalsIgnoreCase(decoration)) {
            attr.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
        }
        font = font.deriveFont(attr);

        String flex = attribute.getPosition();

        // 透明画布
        BufferedImage image = createAlphaBufferImage(width, height);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(bgColor);
        // 填充背景色
        g2d.fillRect(0, 0, width, height);
        // 设置字体颜色
        g2d.setColor(color);

        FontMetrics metrics = g2d.getFontMetrics(font);
        int tWidth = metrics.stringWidth(text) + fontStyle;
        // 不换行
        if ("nowrap".equals(wrap) || (!"pre".equals(wrap) && tWidth <= width) || ("pre".equals(wrap) && (!text.contains("\n")))) {
            // 使用控件定位文本,默认中对齐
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

            BufferedImage t = new BufferedImage(tWidth, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = t.createGraphics();
            // 需要处理上下标
            EptProperties properties = attribute.getSuffix();
            if (properties != null && !"normal".equals(properties.getAlign())) {
                // 小于整数部分且包含数值
                if (StrUtils.containsFloat(text)) {
                    // 提取小数部分
                    Matcher matcher = Pattern.compile("(?<=\\d{1,10}\\.)\\d{2}").matcher(text);
                    if (matcher.find()) {
                        String cents = matcher.group();
                        matcher = Pattern.compile(".*\\d+\\.").matcher(text);
                        if (matcher.find()) {
                            float pFontSize = properties.getFontSize();
                            Font tFont = Font.getFont(font.getFontName(), font);
                            tFont = tFont.deriveFont(fontStyle, pFontSize < 1.0f ? fontSize * pFontSize : pFontSize);
                            Map tAttr = tFont.getAttributes();
                            tAttr.put(TextAttribute.UNDERLINE, -1);
                            tAttr.put(TextAttribute.STRIKETHROUGH, -1);
                            tFont = tFont.deriveFont(tAttr);
                            // 横轴偏移量(小数左侧文本宽度)
                            int offsetX = metrics.stringWidth(matcher.group());
                            // 纵轴偏移量，默认上
                            int offsetY = metrics.getHeight() - metrics.getDescent();

                            if (JLabel.CENTER == vAlign) {
                                offsetY = (height + metrics.getAscent() - metrics.getDescent()) / 2;
                            } else if (JLabel.BOTTOM == vAlign) {
                                offsetY = height - metrics.getDescent();
                            }
                            // 字体度量
                            FontMetrics jMetrics = g2d.getFontMetrics(tFont);
                            graphics.setColor(color);
                            //graphics.drawRect(0, 0, tWidth - 1, height - 1);
                            // 基准线
                            //graphics.drawLine(0, offsetY, tWidth, offsetY);
                            // 上标
                            if ("superscript".equals(properties.getAlign())) {
                                //graphics.drawLine(0, offsetY - fontSize + metrics.getDescent(), tWidth, offsetY - fontSize + metrics.getDescent());
                                int tY = offsetY - fontSize + metrics.getDescent();
                                offsetY = tY + tFont.getSize() - jMetrics.getDescent();
                                //graphics.drawLine(0, offsetY, tWidth, offsetY);
                            }
                            // 替换小数部分替换成2个空格
                            String regex = "(?<=\\d{1,10}\\.)\\d{2}";
                            text = text.replaceAll(regex, "  ");
                            if (!properties.isIncludeDecimal()) {
                                offsetX = offsetX - jMetrics.stringWidth(".");
                                // 移除小数点
                                text = text.replaceAll("(?<=\\d{1,10})\\.", " ");
                            }
                            graphics.setFont(tFont);
                            graphics.drawString(cents, offsetX, offsetY);
                        }
                    }
                }
            }
            // 横轴偏移量
            int offsetX = offsetX(flex, width, tWidth);
            JLabel jText = new JLabel();
            jText.setOpaque(true);
            jText.setForeground(color);
            jText.setBackground(str2color(null));
            jText.setText(text);
            jText.setSize(new Dimension(tWidth, height));
            jText.setFont(font);
            // 默认居左
            jText.setHorizontalAlignment(JLabel.LEFT);
            jText.setVerticalAlignment(vAlign);
            jText.paint(graphics);
            graphics.dispose();
            // 根据计算偏移文本横坐标
            g2d.drawImage(t, offsetX, 0, null);
        } else {
            JTextArea jText = new JTextArea();
            jText.setOpaque(true);
            jText.setBackground(bgColor);
            jText.setForeground(color);
            jText.setFont(font);

            int offsetX, tHeight;
            BufferedImage t;
            // 手动换行
            if ("pre".equals(wrap)) {
                // 去除尾部空格
                text = text.stripTrailing();
                // 根据回车换行
                String[] strings = text.split("\n");
                // 总行数
                int row = strings.length;
                // 最宽文本
                String mString = Arrays.stream(strings).max(Comparator.comparingInt(o -> metrics.stringWidth(o.stripTrailing()))).orElse(strings[0]);
                int maxWidth = metrics.stringWidth(mString);
                jText.setSize(new Dimension(maxWidth, row * metrics.getHeight()));
                jText.setText(text);

                tHeight = row * metrics.getHeight();
                t = new BufferedImage(maxWidth, tHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = t.createGraphics();
                jText.paint(graphics);
                graphics.dispose();
                offsetX = offsetX(flex, width, maxWidth);
            } else {
                // 默认单词换行
                boolean styleWord = attribute.getWordWrap() == null || attribute.getWordWrap();
                int row = 1, tSize = 0, index = 0;
                // 文本长度
                int length = text.length();
                // 非单词换行
                for (int i = 1; i < length; i++) {
                    char ch = text.charAt(i);
                    int skip = i;
                    // 单词换行,且当前字符为单字符
                    if (styleWord && ch > 0x20 && ch < 0x80) {
                        for (int j = i + 1; j < length; j++) {
                            char tch = text.charAt(j);
                            // 空白字符或双字节字符
                            if (tch <= 0x20 || tch >= 0x80) {
                                if (tch <= 0x20) i++;
                                break;
                            }
                            // 连续的单字符
                            i++;
                        }
                    }
                    String str = text.substring(index, i + 1);
                    int size = tSize + metrics.stringWidth(str);
                    // 换行
                    if (size > width) {
                        tSize = metrics.stringWidth(text.substring(skip, i + 1));
                        index = skip;
                        row++;
                    } else if (size == width) {
                        tSize = 0;
                        index = i;
                        row++;
                    }
                }
                // 文本高度
                tHeight = row * metrics.getHeight();
                jText.setSize(new Dimension(width, tHeight));
                jText.setText(text);
                jText.setLineWrap(true);
                jText.setWrapStyleWord(styleWord);

                t = new BufferedImage(width, tHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = t.createGraphics();
                jText.paint(graphics);
                graphics.dispose();
                if (row <= 1) {
                    offsetX = offsetX(flex, width, metrics.stringWidth(text));
                } else {
                    offsetX = 0;
                }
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
        if (attribute.isHasBorder()) {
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
     * 读取远程图片
     *
     * @param uri 图片地址
     */
    private static byte[] remoteImage(String uri) throws IOException {
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        try {
            URL url = new URL(uri);
            connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setReadTimeout(15 * 1000);
            connection.setConnectTimeout(5 * 1000);
            inputStream = connection.getInputStream();

            return inputStream.readAllBytes();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    /**
     * @param src 图片
     */
    public static BufferedImage readImageSrc(String src, final int maxSize) {
        if (src == null || src.isEmpty()) return null;
        try {
            BufferedImage image;
            if (src.startsWith(Constants.HTTP) || src.startsWith(Constants.HTTPS) || src.startsWith("/")) {
                if (src.startsWith("/")) {
                    image = ImageIO.read(new ByteArrayInputStream(remoteImage(VanvConfig.getHttpPre() + src)));
                } else {
                    image = ImageIO.read(new ByteArrayInputStream(remoteImage(src)));
                }
            } else {
                src = src.startsWith("data:image") ? src.substring(src.indexOf(",") + 1) : src;
                byte[] bytes = Base64.getDecoder().decode(src);
                if (src.isEmpty()) throw new CustomI18nException("template.image.data.empty");
                image = ImageIO.read(new ByteArrayInputStream(bytes));
            }
            return Optional.ofNullable(image).map(t -> {
                int width = t.getWidth();
                int height = t.getHeight();
                if (width > maxSize || height > maxSize) {
                    float rate = Math.max(width / (float) maxSize, height / (float) maxSize);
                    log.info("[READ IMAGE SRC]image scale {}", rate);
                    return imageScale(image, (int) (width / rate), (int) (height / rate));
                }
                return t;
            }).orElse(null);
        } catch (IOException e) {
            throw new CustomI18nException("template.image.read", e);
        }
    }
}