package com.vanvov.common.utils.paint;

import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.spring.SpringUtils;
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
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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
                if (attribute.getText() == null || attribute.getText().isEmpty()) continue;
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
                final String vURL = attribute.getImg();
                if (StrUtils.isURL(vURL)) {
                    // 异步执行
                    SpringUtils.getBean(ScheduledExecutorService.class).schedule(() -> {
                        int width = attribute.getWidth();
                        int height = attribute.getHeight();
                        // 读取文件名
                        try (FFmpegFrameGrabber ff = new FFmpegFrameGrabber(new URL(vURL))) {
                            ff.start();
                            int rate = (ff.getImageHeight() / 2 < height) ? 3000 * 1000 : 1200 * 1000;
                            // MP4、分辨率
                            if ((vURL.endsWith(".mp4") || vURL.endsWith(".MP4")) && ff.getImageWidth() <= width && ff.getImageHeight() <= height && ff.getVideoBitrate() <= rate) {
                                ff.stop();
                                ff.release();
                                log.info("源文件无需转码 {}", vURL);
                                return;
                            }

                            final String format = "mp4";
                            String output = vURL.replaceAll("(?<=(http|https)://\\S{1,2000}\\.)([0-9]?[a-zA-Z]+[0-9]*)", format);
                            output = output.replaceAll("(http|https)://\\S{1,2000}profile", VanvConfig.getProfile());

                            File nFile = new File(output);
                            // 原始格式不为MP4且已经转码
                            if (!(vURL.endsWith(".mp4") || vURL.endsWith(".MP4")) && (nFile.exists() && !nFile.isDirectory())) {
                                ff.stop();
                                ff.release();
                                log.info("无需转码 {}", vURL);
                                return;
                            }

                            // 等比缩放
                            if (ff.getImageWidth() > width) {
                                height = (int) (height * (attribute.getWidth() / (float) ff.getImageWidth()));
                            } else if (ff.getImageHeight() > height) {
                                width = (int) (width * (attribute.getHeight() / (float) ff.getImageHeight()));
                            }

                            log.info("转码 {} width:{} height:{} {}", output, width, height, ff.getFrameRate());
                            // 拷贝原始文件
                            if (vURL.endsWith(".mp4") || vURL.endsWith(".MP4")) {
                                ff.stop();
                                ff.release();

                                // 拷贝原始文件操作
                                File tFile = FileUtils.createTempFile();
                                log.info("临时文件 {}", tFile.getAbsolutePath());
                                String tURL = vURL.replaceAll("(http|https)://\\S{1,2000}profile", VanvConfig.getProfile());
                                FileUtils.copy(new File(tURL), tFile, true);

                                try (FFmpegFrameGrabber t = new FFmpegFrameGrabber(tFile); FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(output, width, height, t.getAudioChannels())) {
                                    t.start();
                                    recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                                    recorder.setFormat(format);
                                    recorder.setFrameRate(t.getFrameRate());
                                    recorder.setVideoBitrate(Math.min(t.getVideoBitrate(), rate));
                                    recorder.setAspectRatio(t.getAspectRatio());
                                    recorder.setAudioBitrate(t.getAudioBitrate());
                                    recorder.setAudioOptions(t.getAudioOptions());
                                    recorder.setSampleRate(t.getSampleRate());
                                    recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                                    recorder.setAudioChannels(t.getAudioChannels());
                                    recorder.start();
                                    org.bytedeco.javacv.Frame frame;
                                    do {
                                        frame = t.grabFrame();
                                        recorder.record(frame);
                                    } while (frame != null);
                                    recorder.stop();
                                    recorder.release();

                                    t.stop();
                                    t.release();
                                }
                            } else {
                                try (FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(output, width, height, ff.getAudioChannels())) {
                                    recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                                    recorder.setFormat(format);
                                    recorder.setFrameRate(ff.getFrameRate());
                                    recorder.setVideoBitrate(Math.min(ff.getVideoBitrate(), rate));
                                    recorder.setAspectRatio(ff.getAspectRatio());
                                    recorder.setAudioBitrate(ff.getAudioBitrate());
                                    recorder.setAudioOptions(ff.getAudioOptions());
                                    recorder.setSampleRate(ff.getSampleRate());
                                    recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                                    recorder.setAudioChannels(ff.getAudioChannels());
                                    recorder.start();
                                    org.bytedeco.javacv.Frame frame;
                                    do {
                                        frame = ff.grabFrame();
                                        recorder.record(frame);
                                    } while (frame != null);
                                    recorder.stop();
                                    recorder.release();
                                }
                                ff.stop();
                                ff.release();
                            }
                        } catch (IOException e) {
                            log.error("READ VIDEO:", e);
                        }
                    }, 500, TimeUnit.MILLISECONDS);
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