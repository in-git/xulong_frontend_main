package com.vanvov.common.utils.paint;

import com.google.zxing.WriterException;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.template.json.EptBarCode;
import com.vanvov.modules.template.json.EptElement;
import com.vanvov.modules.template.json.EptQrCode;
import com.vanvov.modules.template.json.EptTemplateBytes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/24 8:49
 * @description:
 */
public final class ImageDrawUtils {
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
     * 纯色比率（红/黄/白/黑）
     *
     * @param image 图片
     */
    public static float colorRatio(BufferedImage image) {
        if (image == null || image.getWidth() == 0 || image.getHeight() == 0) return 1.0f;
        final int BLACK = 0;
        final int WHITE = 255 * 255 * 3;
        final int RED = 255 * 255;
        final int YELLOW = 255 * 255 * 2;

        int count = 0;
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                int rgb = image.getRGB(i, j);
                if (((rgb >> 24) & 0xff) == 0) {// 透明
                    count++;
                } else if (rgb == Color.BLACK.getRGB()) {
                    count++;
                } else if (rgb == Color.WHITE.getRGB()) {
                    count++;
                } else if (rgb == Color.RED.getRGB()) {
                    count++;
                } else if (rgb == Color.YELLOW.getRGB()) {
                    count++;
                } else {
                    int r = (rgb >> 16) & 0xff;
                    int g = (rgb >> 8) & 0xff;
                    int b = rgb & 0xff;
                    int square = r * r + g * g + b * b;

                    if (square - BLACK < 256) {
                        count++;
                    } else if (WHITE - square < 256) {
                        count++;
                    } else if (Math.abs(square - RED) < 256) {
                        count++;
                    } else if (Math.abs(square - YELLOW) < 256) {
                        count++;
                    }
                }

            }
        }
        return count / ((float) (image.getWidth() * image.getHeight()));
    }


    /**
     * 绘制子元素
     *
     * @param elements    待绘制的元素
     * @param maxSize     最大允许的尺寸
     * @param deviceColor 颜色
     * @return 绘制后的数据字节
     */
    public static List<EptTemplateBytes> drawElements(List<EptElement> elements, int maxSize, String deviceColor) throws WriterException {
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
                // 二维码缩放
                qrCode = ImageUtils.imageScale(qrCode, element.getWidth(), element.getHeight(), Image.SCALE_DEFAULT);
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
                    BufferedImage image = ImageUtils.readImageSrc(element.getImg(), maxSize);
                    if (image != null) {
                        long t1 = System.currentTimeMillis();
                        // 缩放
                        image = ImageUtils.imageScale(image, element.getWidth(), element.getHeight());

                        // 静态图保持原图
                        if (!element.isKeep() && "image".equalsIgnoreCase(type)) {
                            eptTemplateBytes.add(new EptTemplateBytes(element, image));
                            log.info("耗时:{}ms w:{} h:{}", System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                        } else {
                            // 计算“纯色”比例,再抖动
                            float ratio = colorRatio(image);
                            if (ratio < 0.65f) {
                                BufferedImage cache = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                                ShakeRGB.ShakeColor color = ShakeRGB.findShakeColor(deviceColor);
                                ShakeRGB.floydSteinberg(image, cache, color);
                                eptTemplateBytes.add(new EptTemplateBytes(element, cache));
                                log.info("ratio {} 抖动耗时:{}ms w:{} h:{}", ratio, System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                            } else {
                                eptTemplateBytes.add(new EptTemplateBytes(element, image));
                                log.info("ratio {} 耗时:{}ms w:{} h:{}", ratio, System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                            }
                        }
                    }
                } catch (CustomException e) {
                    log.error("READ IMAGE:", e);
                }
            }
        }
        return eptTemplateBytes;
    }

    /**
     * 绘制公共部分
     *
     * @param elementList 绘制姓曾几何
     * @param maxSize     最大尺寸
     * @param deviceColor 颜色
     */
    public static List<EptTemplateBytes> drawShareElements(List<EptElement> elementList, int maxSize, String deviceColor) throws WriterException {
        if (elementList == null) return new ArrayList<>();

        List<EptElement> list = elementList.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(t -> !t.getType().contains("d-")).collect(Collectors.toList());
        if (list.size() == 0) return new ArrayList<>();

        return drawElements(list, maxSize, deviceColor);
    }

    /**
     * 绘制动态部分
     *
     * @param elementList 绘制形状集合
     * @param obj         填充数据
     * @param maxSize     最大尺寸
     * @param deviceColor 颜色
     */
    public static List<EptTemplateBytes> drawDynamicElements(List<EptElement> elementList, Map<String, Object> obj, int maxSize, String deviceColor) throws WriterException {
        if (elementList == null) return new ArrayList<>();
        elementList = elementList.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(t -> t.getType().contains("d-")).collect(Collectors.toList());

        List<EptElement> list = new ArrayList<>();
        for (EptElement t : elementList.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(t -> t.getType().contains("d-")).toArray(EptElement[]::new)) {
            // 深拷贝
            EptElement element = CglibBeanCopierUtils.copyProperties(t, EptElement.class);
            String value = " ";
            String name = element.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            String type = element.getType();
            if ("d-barcode".equalsIgnoreCase(type)) {
                Object barCode = obj.get("barCode");
                if (barCode == null || "".equals(barCode)) {
                    continue;
                }
                element.getBarCode().setBarText((String) barCode);
            } else if ("d-qrcode".equalsIgnoreCase(type)) {
                Object qrcodeUrl = obj.get("qrcodeUrl");
                if (qrcodeUrl == null || "".equals(qrcodeUrl)) {
                    continue;
                }
                element.getQrCode().setContext((String) qrcodeUrl);
            } else if ("d-image".equalsIgnoreCase(type)) {
                // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                Object photo = obj.get("goodsPhoto");
                if (photo == null) {
                    continue;
                }
                element.setImg((String) photo);
            } else {
                String text = element.getText();
                // 替换商品内容
                element.setText(text.replaceAll("\\{\\{.+}}", value));
            }
            list.add(element);
        }
        return drawElements(list, maxSize, deviceColor);
    }
}