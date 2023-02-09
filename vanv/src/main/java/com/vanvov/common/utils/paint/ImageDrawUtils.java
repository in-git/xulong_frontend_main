package com.vanvov.common.utils.paint;

import com.google.zxing.WriterException;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.template.json.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.*;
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
     * 逆时针90度（单位：角度）
     */
    public final static int IMAGE_DEGREE = -90;

    /**
     * 缩放图片
     *
     * @param image  原图
     * @param width  缩放宽度
     * @param height 缩放高度
     */
    public static BufferedImage imageScale(BufferedImage image, int width, int height) {
        if (image == null) return null;

        if (image.getWidth() == width && image.getHeight() == height) return image;

        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Image scale = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        Graphics2D g2d = cache.createGraphics();
        // 填充背景色
        g2d.setBackground(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        // 绘制缩放的图像
        g2d.drawImage(scale, 0, 0, null);
        g2d.dispose();
        return cache;
    }

    /**
     * 查找单色数量
     *
     * @param image 图片
     */
    public static int solidColor(BufferedImage image) {
        int count = 0;
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                int rgb = image.getRGB(i, j);
                int r = (rgb & 0xff0000) >> 16;
                int g = (rgb & 0xff00) >> 8;
                int b = (rgb & 0xff);
                if (r < 30 && g < 30 && b < 30) count++;
                else if (r > 225 && ((g > 225 && b > 225) || (g < 30 && b < 30))) count++;
                else if (r > 225 && g > 225 & b < 30) count++;
            }
        }
        return count;
    }

    /**
     * 绘制子元素
     *
     * @param elements 待绘制的元素
     * @return 绘制后的数据字节
     */
    private static List<EptTemplateBytes> drawElements(List<EptElement> elements, EptCanvas canvas) throws WriterException {
        // 最大允许的尺寸
        int maxSize = (canvas.getWidth() > canvas.getHeight() ? canvas.getWidth() : canvas.getHeight()) * 2;
        List<EptTemplateBytes> eptTemplateBytes = new ArrayList<>();
        for (EptElement element : elements) {
            // 支持绘制的图形
            String type = element.getType();
            // 文本
            if ("text".equalsIgnoreCase(type) || "d-text".equalsIgnoreCase(type)) {
                if (element.getText() == null || element.getText().length() == 0) continue;
                BufferedImage text = ImageUtils.drawText(element);
                if (text == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(element, text));
                continue;
            }
            // 条码
            if ("barcode".equalsIgnoreCase(type) || ("d-barcode".equalsIgnoreCase(type))) {
                if (element.getBarCode() == null) continue;
                EptBarCode eptBarCode = element.getBarCode();
                eptBarCode.setWidth(element.getWidth());
                eptBarCode.setHeight(element.getHeight());

                BufferedImage barCode = ImageUtils.drawBarCode(eptBarCode);
                if (barCode == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(element, barCode));
                continue;
            }
            // 二维码
            if (("qrcode".equalsIgnoreCase(type) || ("d-qrcode".equalsIgnoreCase(type)))) {
                if (element.getQrCode() == null) continue;
                EptQrCode eptQrCode = element.getQrCode();
                eptQrCode.setSize(element.getWidth());

                BufferedImage qrCode = ImageUtils.drawQRCode(eptQrCode);
                if (qrCode == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(element, qrCode));
                continue;
            }
            // 矩形
            if ("rect".equalsIgnoreCase(type)) {
                BufferedImage shape = ImageUtils.drawShape(element);
                eptTemplateBytes.add(new EptTemplateBytes(element, shape));
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(type) || "d-image".equalsIgnoreCase(type)) {
                try {
                    BufferedImage image = ImageUtils.readBufferedImage(element.getImg());
                    if (image != null) {
                        int width = image.getWidth();
                        int height = image.getHeight();
                        if (width > maxSize || height > maxSize) {
                            float rate = Math.min(width / (float) maxSize, height / (float) maxSize);
                            eptTemplateBytes.add(new EptTemplateBytes(element, imageScale(image, (int) (width * rate), (int) (height * rate))));
                        } else {
                            eptTemplateBytes.add(new EptTemplateBytes(element, image));
                        }
                    }
                } catch (CustomException e) {
                    log.error("element:", e);
                }
            }

        }
        return eptTemplateBytes;
    }

    /**
     * 绘制动态部分
     *
     * @param elementList 绘制形状集合
     * @param obj         填充数据
     */
    public static List<EptTemplateBytes> dynamicShape(List<EptElement> elementList, Map<String, Object> obj, EptCanvas canvas) throws WriterException {
        if (elementList == null) return Collections.emptyList();
        // 过滤出静态部分
        EptElement[] elements = elementList.stream().filter(t -> {
            String type = t.getType();
            // 未设定的类型
            if (StringUtils.isBlank(type)) return false;
            // 绘制动态图形
            return type.startsWith("d-");
        }).toArray(EptElement[]::new);

        List<EptElement> list = new ArrayList<>();
        for (EptElement element : elements) {
            String value = " ";
            String name = element.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            String type = element.getType();
            if ("d-barcode".equalsIgnoreCase(type)) {
                element.getBarCode().setBarText((String) obj.get("barCode"));
            } else if ("d-qrcode".equalsIgnoreCase(type)) {
                element.getQrCode().setContext((String) obj.get("qrcodeUrl"));
            } else if ("d-image".equalsIgnoreCase(type)) {
                // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                Object photo = obj.get("goodsPhoto");
                element.setImg(photo == null ? null : String.valueOf(photo));
            } else {
                String text = element.getText();
                // 替换商品内容
                element.setText(text.replaceAll("\\{\\{.+}}", value));
            }
            list.add(element);
        }
        return drawElements(list, canvas);
    }

    /**
     * 绘制共有部分
     *
     * @param elementList 绘制形状集合
     */
    public static List<EptTemplateBytes> shareShape(List<EptElement> elementList, EptCanvas canvas) {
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
            return drawElements(elementList, canvas);
        } catch (WriterException e) {
            System.gc();
            throw new CustomException("json write to image error!", e);
        }
    }

    /**
     * 将图形绘制到画布中
     *
     * @param buffer        画布
     * @param templateBytes 绘制图形
     */
    public static void drawBytesToCanvas(EptCanvas canvas, BufferedImage buffer, List<EptTemplateBytes> templateBytes) {
        String deviceColor = canvas.getDeviceColor();
        Graphics2D g2d = buffer.createGraphics();
        // 按图层排序在绘制，防止错位
        templateBytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> {
            BufferedImage image = t.getBuffer();
            // 抖动
            if (t.isSnake()) {
                long t1 = System.currentTimeMillis();
                int i = solidColor(image);
                float percent = i / (float) (image.getWidth() * image.getHeight());
                // 不需要抖动
                if (percent > 0.85f) {
                    log.info("{}% 无需抖动耗时:{} w:{} h:{}", percent * 100, System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                } else {
                    BufferedImage cache = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                    SnakeRGB.SnakeColor color = SnakeRGB.str2snakeColor(deviceColor);
                    SnakeRGB.floydSteinberg(image, cache, color);
                    log.info("{}% 抖动耗时:{} w:{} h:{}", percent * 100, System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                    image = cache;
                }
            }
            int width = t.getWidth();
            int height = t.getHeight();
            // 缩放
            if (t.isScale()) {
                image = imageScale(image, width, height);
            }
            // 坐标偏移量
            int offsetY = t.getY();
            int offsetX = t.getX();
            g2d.drawImage(image, offsetX, offsetY, null);
        });
        // 关闭绘制对象
        g2d.dispose();
    }

    /**
     * @param bytes         画布数据
     * @param templateBytes 绘制图形
     */
    public static BufferedImage drawBytesToCanvas(EptCanvas canvas, byte[] bytes, List<EptTemplateBytes> templateBytes) throws IOException {
        try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
            BufferedImage buffer = ImageIO.read(input);
            drawBytesToCanvas(canvas, buffer, templateBytes);
            return buffer;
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
        BufferedImage buffer = ImageUtils.createWhiteBufferImage(canvas.getWidth(), canvas.getHeight());
        List<EptElement> elementList = Optional.ofNullable(json.getTemplateList()).orElse(Collections.emptyList());
        try {
            List<EptTemplateBytes> templateBytes = drawElements(elementList, canvas);
            if (templateBytes.size() == 0) {
                log.warn(canvas.getName() + " not canvas any shape");
            } else {
                drawBytesToCanvas(canvas, buffer, templateBytes);
            }
        } catch (WriterException e) {
            throw new CustomException("json write to image error!", e);
        } finally {
            System.gc();
        }
        return buffer;
    }
}