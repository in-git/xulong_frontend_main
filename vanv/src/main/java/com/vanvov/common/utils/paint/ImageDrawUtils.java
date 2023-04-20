package com.vanvov.common.utils.paint;

import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptBarCode;
import com.vanvov.modules.common.domain.EptQrCode;
import com.vanvov.modules.common.domain.EptTemplateBytes;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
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
     * 位图默认格式
     */
    public final static String IMAGE_FORMAT = "bmp";
    /**
     * RGB图片默认格斯
     */
    public final static String IMAGE_JPEG_FORMAT = "jpeg";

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
     * @param attributes  待绘制的元素
     * @param maxSize     最大允许的尺寸
     * @param deviceColor 颜色
     * @return 绘制后的数据字节
     */
    public static synchronized List<EptTemplateBytes> drawElements(List<EptAttribute> attributes, int maxSize, String deviceColor) throws WriterException {
        List<EptTemplateBytes> eptTemplateBytes = new ArrayList<>();
        for (EptAttribute attribute : attributes) {
            // 支持绘制的图形
            String type = attribute.getType();
            // 文本
            if ("text".equalsIgnoreCase(type) || "d-text".equalsIgnoreCase(type)) {
                if (attribute.getText() == null || attribute.getText().length() == 0) continue;
                BufferedImage text = ImageUtils.drawText(attribute);
                if (text == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(attribute, text));
                continue;
            }
            // 条码
            if ("barcode".equalsIgnoreCase(type) || ("d-barcode".equalsIgnoreCase(type))) {
                BufferedImage barCode = ImageUtils.drawBarCode(attribute);
                if (barCode == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(attribute, barCode));
                continue;
            }
            // 二维码
            if (("qrcode".equalsIgnoreCase(type) || ("d-qrcode".equalsIgnoreCase(type)))) {
                BufferedImage qrCode = ImageUtils.drawQRCode(attribute);
                if (qrCode == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(attribute, qrCode));
                continue;
            }
            // 矩形
            if ("rect".equalsIgnoreCase(type)) {
                BufferedImage shape = ImageUtils.drawShape(attribute);
                eptTemplateBytes.add(new EptTemplateBytes(attribute, shape));
                continue;
            }
            // 根据视频大小绘制一张黑底白字图
            if ("video".equalsIgnoreCase(type)) {
                attribute.setText("VIDEO");
                attribute.setBgColor("black");
                attribute.setTextColor("white");
                attribute.setPosition("flex-s");
                attribute.setBold(true);
                attribute.setFontSize(String.valueOf(attribute.getHeight() / 4));
                BufferedImage text = ImageUtils.drawText(attribute);
                if (text == null) continue;
                eptTemplateBytes.add(new EptTemplateBytes(attribute, text));
                // 读取视频
                String vURL = attribute.getImg();
                if (StrUtils.isURL(vURL)) {
                    final String format = "mp4";
                    // 原视频路径
                    String[] strings = vURL.split("/");
                    // 视频文件名
                    String filename = strings[strings.length - 1];
                    // 存储到价签路径
                    String output = VanvConfig.getTemplateTagPath() + "/" + FileUtils.prefixName(filename) + "." + format;
                    // 读取文件名
                    try (FFmpegFrameGrabber ff = new FFmpegFrameGrabber(new URL(vURL)); FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(output, attribute.getWidth(), attribute.getHeight(), ff.getAudioChannels())) {
                        // 异步转码
                        ff.start();
                        recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                        recorder.setFormat(format);
                        recorder.setFrameRate(ff.getFrameRate());
                        recorder.setVideoBitrate(ff.getVideoBitrate());
                        recorder.setAspectRatio(ff.getAspectRatio());
                        recorder.setAudioBitrate(ff.getAudioBitrate());
                        recorder.setAudioOptions(ff.getAudioOptions());
                        recorder.setSampleRate(ff.getSampleRate());
                        recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                        recorder.start();
                        // 转码
                        org.bytedeco.javacv.Frame frame;
                        do {
                            frame = ff.grabFrame();
                            recorder.record(frame);
                        } while (frame != null);
                        recorder.stop();
                        recorder.release();
                        ff.stop();
                        ff.release();
                    } catch (IOException e) {
                        log.error("CUT VIDEO:", e);
                    }
                }
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(type) || "d-image".equalsIgnoreCase(type)) {
                try {
                    BufferedImage image = ImageUtils.readImageSrc(attribute.getImg(), maxSize);
                    if (image != null) {
                        long t1 = System.currentTimeMillis();
                        // 缩放
                        image = ImageUtils.imageScale(image, attribute.getWidth(), attribute.getHeight());
                        // 静态图保持原图
                        if (!attribute.isKeep() && "image".equalsIgnoreCase(type)) {
                            eptTemplateBytes.add(new EptTemplateBytes(attribute, image));
                            log.info("耗时:{}ms w:{} h:{}", System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                        } else {
                            // 计算“纯色”比例,再抖动
                            float ratio = colorRatio(image);
                            if (ratio < 0.65f) {
                                BufferedImage cache = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                                ShakeRGB.ShakeColor color = ShakeRGB.findShakeColor(deviceColor);
                                ShakeRGB.floydSteinberg(image, cache, color);
                                eptTemplateBytes.add(new EptTemplateBytes(attribute, cache));
                                log.info("ratio {} 抖动耗时:{}ms w:{} h:{}", ratio, System.currentTimeMillis() - t1, image.getWidth(), image.getHeight());
                            } else {
                                eptTemplateBytes.add(new EptTemplateBytes(attribute, image));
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
     * @param eptAttributes 绘制姓曾几何
     * @param maxSize       最大尺寸
     * @param deviceColor   颜色
     */
    public static List<EptTemplateBytes> drawShareElements(List<EptAttribute> eptAttributes, int maxSize, String deviceColor) throws WriterException {
        if (eptAttributes == null) return new ArrayList<>();

        List<EptAttribute> list = eptAttributes.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(EptAttribute::isShow).filter(t -> !t.getType().contains("d-")).collect(Collectors.toList());
        if (list.size() == 0) return new ArrayList<>();

        return drawElements(list, maxSize, deviceColor);
    }

    /**
     * 绘制动态部分
     *
     * @param eptAttributes 绘制形状集合
     * @param obj           填充数据
     * @param maxSize       最大尺寸
     * @param deviceColor   颜色
     */
    public static List<EptTemplateBytes> drawDynamicElements(List<EptAttribute> eptAttributes, Map<String, Object> obj, int maxSize, String deviceColor) throws WriterException {
        if (eptAttributes == null) return new ArrayList<>();

        List<EptAttribute> list = new ArrayList<>();
        for (EptAttribute t : eptAttributes.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(t -> t.getType().contains("d-")).toArray(EptAttribute[]::new)) {
            // 深拷贝
            EptAttribute attribute = CglibBeanCopierUtils.copyProperties(t, EptAttribute.class);
            String value = " ";
            String name = attribute.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            String type = attribute.getType();
            if ("d-barcode".equalsIgnoreCase(type)) {
                Object barCode = obj.get("barCode");
                if (barCode == null || "".equals(barCode)) {
                    continue;
                }
                EptBarCode eptBarCode = attribute.getBarCode();
                eptBarCode.setBarText(null);
                attribute.setBarCode(eptBarCode);
                attribute.setText((String) barCode);
                list.add(attribute);
            } else if ("d-qrcode".equalsIgnoreCase(type)) {
                Object qrcodeUrl = obj.get("qrcodeUrl");
                if (qrcodeUrl == null || "".equals(qrcodeUrl)) {
                    continue;
                }
                EptQrCode qrCode = attribute.getQrCode();
                qrCode.setContext(null);
                attribute.setQrCode(qrCode);
                attribute.setText((String) qrcodeUrl);
                list.add(attribute);
            } else if ("d-image".equalsIgnoreCase(type)) {
                // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                Object photo = obj.get("goodsPhoto");
                if (photo == null) {
                    continue;
                }
                attribute.setImg((String) photo);
                list.add(attribute);
            } else {
                String text = attribute.getText();
                // 替换商品内容
                attribute.setText(text.replaceAll("\\{\\{.+}}", value));
                list.add(attribute);
            }
        }
        return drawElements(list, maxSize, deviceColor);
    }
}