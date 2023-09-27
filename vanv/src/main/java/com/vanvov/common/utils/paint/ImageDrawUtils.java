package com.vanvov.common.utils.paint;

import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.modules.common.domain.EptAttribute;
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
    public static List<EptTemplateBytes> drawElements(List<EptAttribute> attributes, int maxSize, String deviceColor) throws WriterException {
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
                    if (vURL.endsWith(".mp4") || vURL.endsWith(".MP4")) {
                        log.info("不用转换视频格式 {}", vURL);
                        continue;
                    }
                    final String format = "mp4";
                    // 视频路径
                    String[] strings = vURL.split("/");
                    // 视频文件名
                    String filename = FileUtils.prefixName(strings[strings.length - 1]) + "." + format;
                    // 转成MP4格式,存储到公共目录
                    String output = VanvConfig.getCommonPath() + "/" + filename;
                    if (FileUtils.isFile(output) && FileUtils.exist(output)) {
                        log.info("转码视频已存在  {}", output);
                        continue;
                    }
                    log.info("转码视频路径  {}", output);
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
                        recorder.setAudioChannels(ff.getAudioChannels());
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
                        log.error("TRANSCODE VIDEO:", e);
                    }
                }
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(type) || "d-image".equalsIgnoreCase(type)) {

                BufferedImage image = null;
                try {
                    image = ImageUtils.readImageSrc(attribute.getImg(), maxSize);
                } catch (Exception e) {
                    log.error("Image loading error!", e);
                }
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
            }
        }
        return eptTemplateBytes;
    }
}