package com.vanvov.common.utils.file;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.vanvov.common.core.domain.Positioner;
import com.vanvov.common.utils.PositionerTool;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.AttributedString;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zsj
 * @description 前端图片处理后端化工具类
 * @date Sep 21, 2022 Wed 9:42
 * @remark 包括模板预览、条形码、二维码等
 */

public class ImageBackendingUtils {
    /**
     * 存放条形码参数
     */
    private static final Map<EncodeHintType, Object> hints = new HashMap<>();

    /**
     * 存放定位器的中选定相对位置的（字符串）标识，与其序号的映射关系
     */
    private static final Map<String, Integer> mapPositionerAt_Order = new HashMap<>();

    /**
     * 画布缺省的（背景）颜色
     */
    private static final Color DEFAULT_CANVAS_COLOR = Color.WHITE;

    /**
     * 条形码缺省的边白宽度
     */
    private static final int DEFAULT_BAR_CODE_MARGIN = 10;

    /**
     * 二维码缺省的边白宽度
     */
    private static final int DEFAULT_QR_CODE_MARGIN = 2;

    private static final String TEXT_FONT_FAMILY_DEFAULT = "微软雅黑" ;

    private static final int TEXT_FONTSIZE_DEFAULT = 12;

    private static final String PREVIEW_IMAGE_FORMAT = "bmp" ;

    static {
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");

        mapPositionerAt_Order.put("flex-q", 1);
        mapPositionerAt_Order.put("flex-w", 2);
        mapPositionerAt_Order.put("flex-e", 3);
        mapPositionerAt_Order.put("flex-a", 4);
        mapPositionerAt_Order.put("flex-s", 5);
        mapPositionerAt_Order.put("flex-d", 6);
        mapPositionerAt_Order.put("flex-z", 7);
        mapPositionerAt_Order.put("flex-x", 8);
        mapPositionerAt_Order.put("flex-c", 9);
    }

    /**
     * 设置背景为白色（工具方法）
     *
     * @param g2d Graphics2D提供对几何形状、坐标转换、颜色管理和文本布局更为复杂的控制
     */
    private static void setColorWhite(Graphics2D g2d, int width, int height) {
        g2d.setColor(Color.WHITE);

        // 填充整个屏幕
        g2d.fillRect(0, 0, width, height);

        // 恢复笔刷默认颜色设置
        g2d.setColor(Color.BLACK);
    }

    /**
     * 设置背景为指定颜色（工具方法）
     *
     * @param g2d     画笔对象
     * @param width   区域宽度度
     * @param height  区域高度
     * @param bgColor 背景色（字符串）
     */
    private static void setColor(Graphics2D g2d, int width, int height, String bgColor) throws NoSuchFieldException, IllegalAccessException {
        Field field = Color.class.getField(bgColor);
        Color colorToFill = (Color) field.get(null);

        g2d.setColor(colorToFill);

        // 填充整个屏幕
        g2d.fillRect(0, 0, width, height);

        // 恢复笔刷默认颜色设置
        g2d.setColor(Color.BLACK);
    }

    /**
     * 设置背景为指定颜色（工具方法）
     *
     * @param g2d     画笔对象
     * @param width   区域宽度度
     * @param height  区域高度
     * @param bgColor 背景色（字符串）
     */
    private static void setColor(Graphics2D g2d, int width, int height, Color bgColor) {
        g2d.setColor(bgColor);

        // 填充整个屏幕
        g2d.fillRect(0, 0, width, height);

        // 恢复笔刷默认颜色设置
        g2d.setColor(Color.BLACK);
    }

    /**
     * 设置Graphics2D属性（抗锯齿）
     *
     * @param g2d Graphics2D提供对几何形状、坐标转换、颜色管理和文本布局更为复杂的控制
     */
    private static void setGraphics2D(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);

        Stroke s = new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER);
        g2d.setStroke(s);
    }

    /**
     * 获取条形码图片对象（数组版本）
     *
     * @param codeValue     条形码内容
     * @param barWidth      宽度
     * @param barHeight     高度
     * @param barFGRGBValue 条形码前景色
     * @param barBGRGBValue 条形码背景色
     * @return BufferedImage 条形码的图片对象
     * @remark 为了切合实际业务需要而编写（Sep 21, 2022 Wed 11:03）
     */
    private static BufferedImage[] genBarCodeImages(String[] codeValue, int[] barWidth, int[] barHeight, int[] barFGRGBValue, int[] barBGRGBValue) {
        int iScale = codeValue.length;

        BufferedImage[] bufImgArrayRet = new BufferedImage[iScale];

        Writer writer = new Code128Writer();

        // 编码内容, 编码类型, 宽度, 高度, 设置参数
        BitMatrix bitMatrix;
        // 指定条形码前景色、背景色
        MatrixToImageConfig imageConfig;

        try {
            for (int i = 0; i < iScale; i++) {
                bitMatrix = writer.encode(codeValue[i], BarcodeFormat.CODE_128, barWidth[i], barHeight[i], hints); //codeValue[i]内容为空白则报错
                // 指定条形码前景色、背景色
                imageConfig = new MatrixToImageConfig(barFGRGBValue[i], barBGRGBValue[i]);

                bufImgArrayRet[i] = MatrixToImageWriter.toBufferedImage(bitMatrix, imageConfig);
            }
        } catch (WriterException e) {
            throw new RuntimeException("条形码内容写入失败");
        }

        return bufImgArrayRet;
    }

    /**
     * 获取含条形码的整张图（数组版本）
     *
     * @param picWidth   整张图宽度
     * @param picHeight  整张图高度
     * @param codeImage  条形码图片
     * @param codeStartX 条形码起始位置（横轴）
     * @param codeStartY 条形码起始位置（纵轴）
     * @param bottomStr  底部文字
     * @param saveToPath 整体图片（很条形码）保存路径
     * @return 条形码图片对象
     * @remark @remark 为了切合实际业务需要而编写（Sep 21, 2022 Wed 11:15）
     */
    private static void genBasicBarCodes(int picWidth, int picHeight, BufferedImage[] codeImage, int[] codeStartX, int[] codeStartY, String[] bottomStr, String saveToPath) throws IOException {
        int fontSize = 12;

        // 文字与条形码之间的间隔
        int wordAndCodeSpacing = 3;

        // 定义字体、字型、字号
        Font font = new Font("微软雅黑", Font.PLAIN, fontSize);

        BufferedImage picImage = new BufferedImage(picWidth, picHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = picImage.createGraphics();

        // 抗锯齿
        setGraphics2D(g2d);

        // 设置背景色为白色
        setColorWhite(g2d, picImage.getWidth(), picImage.getHeight());

        // 设置字体、字型、字号
        g2d.setFont(font);

        for (int i = 0; i < codeImage.length; i++) {
            // 取得二维码的尺寸
            int barImageWidth = codeImage[i].getWidth();
            int barImageHeight = codeImage[i].getHeight();

            // 画条形码到新的面板
            g2d.drawImage(codeImage[i], codeStartX[i], codeStartY[i], barImageWidth, barImageHeight, null);

            // 文字长度
            int strWidth = g2d.getFontMetrics().stringWidth(bottomStr[i]);

            // 文字X轴开始坐标，这里是居中
            int strStartX = codeStartX[i] + (codeImage[i].getWidth() - strWidth) / 2;

            // 文字Y轴开始坐标
            int strStartY = codeStartY[i] + barImageHeight + fontSize + wordAndCodeSpacing;

            // 绘画底端条形码文字
            g2d.drawString(bottomStr[i], strStartX, strStartY);
        }

        g2d.dispose();

        ImageIO.write(picImage, saveToPath.substring(saveToPath.lastIndexOf(".") + 1), new File(saveToPath));
    }

    /**
     * 获取条形码（对外调用；数组版本）
     *
     * @param picWidth   整合图片的宽度
     * @param picHeight  整合图片的高度
     * @param codeValue  条形码内容
     * @param codeStartX 条形码起始位置（横轴）
     * @param codeStartY 条形码起始位置（纵轴）
     * @param barWidth   条形码宽度
     * @param barHeight  条形码高度
     * @param barFGColor 条形码本身前景色
     * @param barBGColor 条形码本身背景色
     * @param saveToPath 条形码最终保存路径
     * @remark 为了切合实际业务需要而编写（Sep 21, 2022 Wed 11:03）
     */
    public static void getBarCodesFilePath(int picWidth, int picHeight, String[] codeValue, int[] codeStartX, int[] codeStartY, int[] barWidth, int[] barHeight, String[] barFGColor, String[] barBGColor, String saveToPath) throws IllegalAccessException, NoSuchFieldException, IOException {
        int iScale = codeValue.length;

        int[] iColorBarFGArray = new int[iScale];
        int[] iColorBarBGArray = new int[iScale];

        for (int i = 0; i < iScale; i++) {
            Field fieldFGColor = Color.class.getField(barFGColor[i]);
            Color colorBarFG = (Color) fieldFGColor.get(null);

            iColorBarFGArray[i] = colorBarFG.getRGB();
        }

        for (int i = 0; i < iScale; i++) {
            Field fieldBGColor = Color.class.getField(barBGColor[i]);
            Color colorBarBG = (Color) fieldBGColor.get(null);

            iColorBarBGArray[i] = colorBarBG.getRGB();
        }

        genBasicBarCodes(picWidth, picHeight, genBarCodeImages(codeValue, barWidth, barHeight, iColorBarFGArray, iColorBarBGArray), codeStartX, codeStartY, codeValue, saveToPath);
    }

    /**
     * 获取（单一）条形码的图片对象（辅助方法）
     *
     * @param codeValue     条形码内容
     * @param barWidth      宽度
     * @param barHeight     高度
     * @param barFGRGBValue 条形码前景色
     * @param barBGRGBValue 条形码背景色
     * @return BufferedImage 条形码的图片对象
     * @remark 整理于Sep 22, 2022 Thu 8:24
     */
    private static BufferedImage genBarCodeImage(String codeValue, int barWidth, int barHeight, int barFGRGBValue, int barBGRGBValue) {
        Writer writer = new Code128Writer();

        // 编码内容, 编码类型, 宽度, 高度, 设置参数
        BitMatrix bitMatrix;

        try {
            hints.put(EncodeHintType.MARGIN, DEFAULT_BAR_CODE_MARGIN);
            bitMatrix = writer.encode(codeValue, BarcodeFormat.CODE_128, barWidth, barHeight, hints);
        } catch (WriterException e) {
            throw new RuntimeException("条形码内容写入失败");
        }

        // 指定条形码前景色、背景色
        MatrixToImageConfig imageConfig = new MatrixToImageConfig(barFGRGBValue, barBGRGBValue);

        return MatrixToImageWriter.toBufferedImage(bitMatrix, imageConfig);
    }

    /**
     * 生成包含（单一）条形码的整张图（画布采用默认底色-白色）[辅助方法]
     *
     * @param codeImage  条形码图片
     * @param bottomStr  底部文字
     * @param showText   是否在条形码底端显示其对应信息
     * @param saveToPath 整体图片（很条形码）保存路径
     * @remark 整理于Sep 22, 2022 Thu 8:26
     */
    private static void genBasicBarCode(BufferedImage codeImage, String bottomStr, boolean showText, String saveToPath) throws NoSuchFieldException, IllegalAccessException, IOException {
        // 取得条形码的尺寸
        int barImageWidth = codeImage.getWidth();
        int barImageHeight = codeImage.getHeight();

        // 条形码相对其容器（底图）的偏移量
        int codeOffsetX = 0, codeOffsetY = 3;

        int fontSize = 12;

        // 定义字体、字型、字号
        Font font = new Font("微软雅黑", Font.PLAIN, fontSize);

        int bottomImgWidth = barImageWidth + 2;
        int bottomImgHeight = barImageHeight + 8; //8可看作是经验值

        if (showText) {
            bottomImgHeight = barImageHeight + 2 * fontSize; //文字最终居于条形码下边缘与底图下边缘的中间位置
        }

        // 底图尺寸设置为二维码的尺寸带偏移值
        BufferedImage picImage = new BufferedImage(bottomImgWidth, bottomImgHeight, BufferedImage.TYPE_INT_RGB);

        Graphics2D g2d = picImage.createGraphics();

        // 抗锯齿
        setGraphics2D(g2d);

        // 设置背景色
        setColor(g2d, bottomImgWidth, bottomImgHeight, DEFAULT_CANVAS_COLOR);

        // 条形码默认居中显示
        int codeStartX = (bottomImgWidth - barImageWidth) / 2 + codeOffsetX;
        int codeStartY = codeOffsetY + 1;

        // 画条形码到新的面板
        g2d.drawImage(codeImage, codeStartX, codeStartY, barImageWidth, barImageHeight, null);

        if (showText) {
            // 文字与条形码之间的间隔
            int wordAndCodeSpacing = 3;

            // 文字长度
            int strWidth = g2d.getFontMetrics().stringWidth(bottomStr);

            // 文字X轴开始坐标，这里是居中
            int strStartX = codeStartX + (codeImage.getWidth() - strWidth) / 2;

            // 文字Y轴开始坐标
            int strStartY = codeStartY + barImageHeight + fontSize + wordAndCodeSpacing;

            // 设置字体、字型、字号
            g2d.setFont(font);

            // 绘画底端条形码文字
            g2d.drawString(bottomStr, strStartX, strStartY);
        }

        g2d.dispose();

        ImageIO.write(picImage, saveToPath.substring(saveToPath.lastIndexOf(".") + 1), new File(saveToPath));
    }


    /**
     * 生成（单一）条形码（对外调用）
     *
     * @param codeValue  条形码内容
     * @param barWidth   条形码宽度
     * @param barHeight  条形码高度
     * @param barFGColor 条形码本身前景色
     * @param barBGColor 条形码本身背景色
     * @param showText   是否在条形码底端显示其对应信息
     * @param saveToPath 条形码最终保存路径
     * @remark 整理于Sep 22, 2022 Thu 8:28
     */
    public static void getBarCodeFilePath(String codeValue, int barWidth, int barHeight, String barFGColor, String barBGColor, boolean showText, String saveToPath) throws IllegalAccessException, NoSuchFieldException, IOException {
        Color colorBarFG, colorBarBG;

        if (!barFGColor.toLowerCase().equals("transparent")) {
            Field fieldFGColor = Color.class.getField(barFGColor);
            colorBarFG = (Color) fieldFGColor.get(null);
        } else {
            colorBarFG = new Color(0, 0, 0, 0); //透明色
        }

        if (!barBGColor.toLowerCase().equals("transparent")) {
            Field fieldBGColor = Color.class.getField(barBGColor);
            colorBarBG = (Color) fieldBGColor.get(null);
        } else {
            colorBarBG = new Color(0, 0, 0, 0); //...
        }

        genBasicBarCode(genBarCodeImage(codeValue, barWidth, barHeight, colorBarFG.getRGB(), colorBarBG.getRGB()), codeValue, showText, saveToPath);
    }


    /**
     * 绘制形状
     *
     * @param bufImage 画布对象
     * @param region   形状对象
     * @return 经在其绘制形状的（最新）画布对象
     * @remark Sep 27, 2022 Tue 8:30
     */
    public static BufferedImage shapeDraw(BufferedImage bufImage, EmbeddedRegion region) throws NoSuchFieldException, IllegalAccessException {
        // （内嵌的）框型的起始点坐标
        int iX = region.getOffsetX(), iY = region.getOffsetY();

        String strShapeType, strBorderColor, strText, strTextColor, strBgColor;
        int iShapeWidth, iShapeHeight, iBorderWidth;
        boolean bHasBorder;

        Color colorShapeBG, colorBorder, colorText;
        Font fontForText;
        //FontMetrics fontMetrics;
        String strFontFamily, strFontSize;
        int iFontSize;

        strShapeType = region.getShapeClass(); //jsonImgData.getString("class");

        iShapeWidth = region.getWidth();
        iShapeHeight = region.getHeight();

        bHasBorder = region.isHasBorder();
        strBorderColor = region.getBorderColor();
        iBorderWidth = region.getBorderWidth();
        strText = region.getText(); //形状内的文本（对应前端传递的json字串的key："text"）
        strTextColor = region.getTextColor();
        strBgColor = region.getBgColor();

        strFontFamily = region.getFontFamily(); //字体名称（例如zfull，表示Zfull-GB）
        strFontSize = region.getFontSize(); //字体大小（例如，18px）

        if (StrUtil.isNotEmpty(strFontSize)) {
            iFontSize = Integer.parseInt(strFontSize);
        } else {
            iFontSize = TEXT_FONTSIZE_DEFAULT; //没有提供，则设置为默认值
        }

        // 设置框型背景色
        if (StrUtil.isNotEmpty(strBgColor)) {
            if (strBgColor.equals("transparent")) {
                colorShapeBG = new Color(0, 0, 0, 0); //设为透明
            } else {
                colorShapeBG = (Color) Color.class.getField(strBgColor).get(null);
            }
        } else {
            colorShapeBG = Color.WHITE;
        }

        if (StrUtil.isNotEmpty(strBorderColor)) {
            colorBorder = (Color) Color.class.getField(strBorderColor).get(null); //框型边缘色
        } else {
            colorBorder = Color.BLACK;
        }

        colorText = (Color) Color.class.getField(strTextColor).get(null); //文本前景色

        Graphics2D g2D = (Graphics2D) bufImage.getGraphics(); //获取画笔

        if (bHasBorder) {
            g2D.setColor(colorBorder);
            g2D.setStroke(new BasicStroke(iBorderWidth)); //框型的边缘粗度
        }

        switch (strShapeType) {
            case "rect": //矩形
                // 绘制框型的外观（边线）
                g2D.drawRect(iX, iY, iShapeWidth, iShapeHeight);

                // 为此框型填充底色（默认白色）
                g2D.setColor(colorShapeBG);

                if (StrUtil.isNotEmpty(strBgColor) && strBgColor.equals("transparent")) {
                    g2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0));
                }

                g2D.fillRect(iX + 1, iY + 1, iShapeWidth - 1, iShapeHeight - 1); //偏移1是因为左上角两条边线（被填充色覆盖了而）显示不出
                break;
            case "oval": //椭圆（圆形为其特例，即width=height时的椭圆）
                // ...
                g2D.drawOval(iX, iY, iShapeWidth, iShapeHeight);

                // ...
                g2D.setColor(colorShapeBG);
                g2D.fillOval(iX, iY, iShapeWidth, iShapeHeight);
                break;
            case "arc": //弧形
                // ...
                g2D.drawArc(iX, iY, iShapeWidth, iShapeHeight, 30, 60); //测试数据（待接收传参）

                // ...
                g2D.setColor(colorShapeBG);
                g2D.fillArc(iX, iY, iShapeWidth, iShapeHeight, 30, 60); //...
                break;
            case "roundRect": //圆角矩形
                // ...
                g2D.drawRoundRect(iX, iY, iShapeWidth, iShapeHeight, 40, 80); //...

                // ...
                g2D.setColor(colorShapeBG);
                g2D.fillRoundRect(iX, iY, iShapeWidth, iShapeHeight, 40, 80); //...
                break;
            case "polyGon": //多边形
                // 以六边形为例
                Polygon polygon = new Polygon(new int[]{10, 180, 90, 110, 130, 50}, new int[]{15, 55, 95, 115, 135, 180}, 6); //...
                // ...
                g2D.drawPolygon(polygon);

                // ...
                g2D.setColor(colorShapeBG);
                g2D.fillPolygon(polygon);
                break;
            default:
                break;
        }

        // 处理形状里面的文本...

        if (StrUtil.isNotEmpty(strText)) {
            if (StrUtil.isNotEmpty(strFontFamily) && strFontFamily.toLowerCase().equals("zfull")) {
                fontForText = new Font("Zfull-GB", Font.PLAIN, iFontSize);
            } else {
                fontForText = new Font(strFontFamily, Font.PLAIN, iFontSize);
            }

            AttributedString attrString = new AttributedString(strText);
            attrString.addAttribute(TextAttribute.FONT, fontForText);
            attrString.addAttribute(TextAttribute.FOREGROUND, colorText);

            //fontMetrics = g2D.getFontMetrics(fontForText);
            //int iTextLength = fontMetrics.stringWidth(strText);
            //int iFontHeight = fontMetrics.getHeight();

            // 在内嵌框型的居中位置开始绘制文本...
            //g2D.drawString(attrString.getIterator(), iX + (iShapeWidth - iTextLength) / 2, iY + (iShapeHeight - iFontSize) / 2 + iFontSize); //[纵向调整（使得文本落于框型内）]最后一参数曾使用：+ Math.round(0.8 * iFontHeight)
            // 使文本从内嵌框型的左上角开始绘制（实现九宫格算法之前）...
            g2D.drawString(attrString.getIterator(), iX, iY + iFontSize);
        }

        g2D.dispose(); //释放画笔资源

        return bufImage;
    }

    /**
     * 绘制文本
     *
     * @param bufImage 画布对象
     * @param region   内嵌区域对象（文本）
     * @return 经在其绘制文本的（最新）画布对象
     * @remark 此方法，静态文本、动态文本通用
     * @datetime Sep 30，2022 Fri 15:49/Oct 19/20，2022 Wed/Thu
     */
    public static BufferedImage textDraw(BufferedImage bufImage, EmbeddedRegion region) throws NoSuchFieldException, IllegalAccessException {
        // 文本的起始点坐标
        int iX = region.getOffsetX(), iY = region.getOffsetY();

        int iTextRectWidth = region.getWidth(), iTextRectHeight = region.getHeight();

        String strText, strTextColor, strBgColor;

        Color colorText, colorBG;
        Font fontForText;
        String strFontFamily, strFontSize, strFontStyle, strDecoration;
        boolean bIsBold;
        int iFontSize, iFontStyle;

        strText = region.getText(); //要绘制的文本
        strTextColor = region.getTextColor();
        strBgColor = region.getBgColor();

        strFontFamily = region.getFontFamily();
        strFontSize = region.getFontSize();
        bIsBold = region.isBold();
        iFontStyle = Font.PLAIN;
        strFontStyle = region.getFontStyle();
        strDecoration = region.getDecoration();

        if (StrUtil.isNotEmpty(strFontSize)) {
            iFontSize = Integer.parseInt(strFontSize);
        } else {
            iFontSize = TEXT_FONTSIZE_DEFAULT;
        }

        if (ObjectUtil.isNotNull(bIsBold) && bIsBold) {
            iFontStyle |= Font.BOLD;
        }

        if (StrUtil.isNotEmpty(strFontStyle)) {
            if (strFontStyle.equalsIgnoreCase("italic")) {
                iFontStyle |= Font.ITALIC;
            }
        }

        if (StringUtils.isEmpty(strFontFamily)) { //多数情况
            fontForText = new Font(TEXT_FONT_FAMILY_DEFAULT, iFontStyle, iFontSize);
        } else {
            if (strFontFamily.toLowerCase().equals("zfull")) {
                fontForText = new Font("Zfull-GB", iFontStyle, iFontSize);
            } else {
                fontForText = new Font(strFontFamily, iFontStyle, iFontSize);
            }
        }

        if (StrUtil.isNotEmpty(strTextColor) && !strTextColor.toLowerCase().equals("transparent")) {
            colorText = (Color) Color.class.getField(strTextColor).get(null); //文本前景色
        } else {
            //colorText = Color.WHITE; //前端没有传递文本前景色，则默认置为白色
            colorText = null; //前端不传文本颜色的话，后端宁愿报错（前端明确沟通）
        }

        if (StrUtil.isNotEmpty(strBgColor) && !strBgColor.toLowerCase().equals("transparent")) {
            colorBG = (Color) Color.class.getField(strBgColor).get(null); //文本背景色
        } else {
            colorBG = new Color(0, 0, 0, 0); //...（即：背景置为[完全]透明色）
        }

        AttributedString attrString = new AttributedString(strText);
        attrString.addAttribute(TextAttribute.FONT, fontForText);
        attrString.addAttribute(TextAttribute.FOREGROUND, colorText);
        attrString.addAttribute(TextAttribute.BACKGROUND, colorBG);

        if (StrUtil.isNotEmpty(strDecoration)) {
            if (strDecoration.equalsIgnoreCase("underline")) {
                attrString.addAttribute(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
            } else if (strDecoration.equalsIgnoreCase("line-through")) {
                attrString.addAttribute(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
            }
        }

        Graphics2D g2D = (Graphics2D) bufImage.getGraphics(); //获取画笔

        FontMetrics fm = g2D.getFontMetrics(fontForText);
        int iTextLength = fm.stringWidth(strText);
        //int iFontHeight = fm.getHeight();
        // 下面的iMiniOffset_Y曾使用：+(int)(fm.getHeight() * (5.0 / 6))、+(iTextRectHeight - iFontSize) / 2 + iFontSize)和+iFontSize
        int iMiniOffset_X = (iTextRectWidth - iTextLength) / 2, iMiniOffset_Y = (iTextRectHeight - iFontSize) / 2 + (int) (iFontSize * (5.0 / 6)); //
        int iFinalX = iX + iMiniOffset_X, iFinalY = iY + iMiniOffset_Y;

        if (iFontSize >= 12 && iFontSize <= 24) {
            iFinalY += 4;
        }

        // 绘制文本的外围框
        //g2D.drawRect(iX, iY, iTextRectWidth, iTextRectHeight); //不应绘制
        g2D.setColor(colorBG);
        g2D.fillRect(iX, iY, iTextRectWidth, iTextRectHeight);
        g2D.setColor(colorText); //恢复画笔用色

        // 绘制文本...

        // 所选不是居中位置的话，须校准起点位置和（直接）外围框的宽度和高度...
        String strLocateId = region.getPositionerAt();

        if (!strLocateId.equalsIgnoreCase("flex-s")) {
            Positioner positioner = new Positioner(iX, iY, iTextRectWidth, iTextRectHeight, mapPositionerAt_Order.get(strLocateId));
            int[] startPoint = PositionerTool.getStartPoint(positioner);

            iX = startPoint[0];
            iY = startPoint[1];

            iTextRectWidth /= 3;
            iTextRectHeight /= 3;

            // 重新计算
            iMiniOffset_X = (iTextRectWidth - iTextLength) / 2;
            iMiniOffset_Y = (iTextRectHeight - iFontSize) / 2 + (int) (iFontSize * (5.0 / 6));

            if (StringUtils.equalsAnyIgnoreCase(strLocateId, "flex-q", "flex-a", "flex-z")) { //第一列，特殊处理（小格子不足文本长度，则对齐左边界）
                iMiniOffset_X = Math.max(iMiniOffset_X, 0);
            } else if (StringUtils.equalsAnyIgnoreCase(strLocateId, "flex-e", "flex-d", "flex-c")) { //最后一列，特殊处理（小格子不足文本长度，则对齐右边界）
                if (iTextLength > iTextRectWidth) {
                    iMiniOffset_X = iTextRectWidth - iTextLength; //负值，后续逻辑表示自（横向）起点（向左）前移
                }
            }

            if (StringUtils.equalsAnyIgnoreCase(strLocateId, "flex-q", "flex-w", "flex-e")) { //第一行，特别处理
                iMiniOffset_Y += (iFontSize / 3 + 2);
            }

            iFinalX = iX + iMiniOffset_X;
            iFinalY = iY + iMiniOffset_Y;
        }

        // 文本在（直接）外框内部居中
        g2D.drawString(attrString.getIterator(), iFinalX, iFinalY);

        g2D.dispose(); //搁笔

        return bufImage;
    }
}
