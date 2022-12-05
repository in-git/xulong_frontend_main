package com.vanvov.common.utils.file;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate:2022/11/24 8:49
 * @description:
 */
@Slf4j
public class ImageDrawUtils {
    /**
     * 图片格式
     */
    public final static String IMAGE_FORMAT = "bmp";
    /**
     * 默认旋转90度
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
     * 取二值化屏幕类型
     *
     * @param deviceType 屏幕类型
     * @return RGBTriple[]
     */
    private static RGBTriple[] getPalette(int deviceType) {

        final RGBTriple[] palette;

        if (deviceType == 1) {
            //黑白红价签
            palette = new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0)};
        } else if (deviceType == 2) {
            //黑白黄价签
            palette = new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255), new RGBTriple(255, 255, 0)};
        } else if (deviceType == 3) {
            palette = new RGBTriple[]{new RGBTriple(255, 255, 255), new RGBTriple(255, 0, 0)};
        } else {
            //黑白价签
            palette = new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)};
        }
        return palette;
    }

    /**
     * 核心算法，二值化处理
     *
     * @param image   图片
     * @param palette 屏幕类型
     * @return 二值化数组， 0表示黑，1表示白，2表示红或黄（假定红和黄色不同时存在）
     */
    private static byte[][] floydSteinbergDither(RGBTriple[][] image, RGBTriple[] palette) {
        byte[][] result = new byte[image.length][image[0].length];

        for (int y = 0; y < image.length; y++) {
            for (int x = 0; x < image[y].length; x++) {
                RGBTriple currentPixel = image[y][x];
                byte index = findNearestColor(currentPixel, palette);
                result[y][x] = index;

                for (int i = 0; i < 3; i++) {
                    int error = (currentPixel.channels[i] & 0xff) - (palette[index].channels[i] & 0xff);
                    if (x + 1 < image[0].length) {
                        image[y][x + 1].channels[i] = plus_truncate_uchar(image[y][x + 1].channels[i], (error * 7) >> 4);
                    }
                    if (y + 1 < image.length) {
                        if (x - 1 > 0) {
                            image[y + 1][x - 1].channels[i] = plus_truncate_uchar(image[y + 1][x - 1].channels[i], (error * 3) >> 4);
                        }
                        image[y + 1][x].channels[i] = plus_truncate_uchar(image[y + 1][x].channels[i], (error * 5) >> 4);
                        if (x + 1 < image[0].length) {
                            image[y + 1][x + 1].channels[i] = plus_truncate_uchar(image[y + 1][x + 1].channels[i], (error) >> 4);
                        }
                    }

                }

            }
        }
        return result;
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
                // System.out.println(to[i][j]);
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
     * @param a
     * @param b
     * @return
     */
    private static byte plus_truncate_uchar(byte a, int b) {
        if ((a & 0xff) + b < 0) {
            return 0;
        } else if ((a & 0xff) + b > 255) {
            return (byte) 255;
        } else {
            return (byte) (a + b);
        }
    }

    /**
     * @param color
     * @param palette
     * @return
     */
    private static byte findNearestColor(RGBTriple color, RGBTriple[] palette) {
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
     * 二值化颜色类
     *
     * @author duxuefu
     * @date 2019-09-16
     */
    public static class RGBTriple {
        final byte[] channels;

        RGBTriple(int R, int G, int B) {
            channels = new byte[]{(byte) R, (byte) G, (byte) B};
        }
    }

    /**
     * @param templates 模板数据
     * @param goods     商品数据
     * @param image     临时图片
     */
    public static void json2image(List<EmbeddedRegion> templates, Map<String, Object> goods, BufferedImage image) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
        // 静态信息
        if (image == null) {
            throw new CustomException("请传入静态绘制信息");
        }
        // 没有动态属性需要绘制
        if (templates == null || templates.isEmpty()) return;
        //没有额外的动态属性值
        if (goods == null) return;
        // 拷贝一份操作
        List<EmbeddedRegion> templateList = JSON.parseArray(JSON.toJSONString(templates), EmbeddedRegion.class);

        String shapeType;
        for (EmbeddedRegion template : templateList) {
            shapeType = template.getShapeClass();
            // 条形码
            if ("d-barcode".equalsIgnoreCase(shapeType)) {
                String code = (String) goods.get(template.getDesc());
                template.setText(StrUtil.isNotEmpty(code) ? code : "http://www.xl-scan.cn/");
                ImageBackendingUtils.barcodeDraw(image, template);
                continue;
            }
            //  二维码
            if ("d-qrcode".equalsIgnoreCase(shapeType)) {
                String url = (String) goods.get(template.getDesc());
                template.setText(StrUtil.isNotEmpty(url) ? url : "http://www.xl-scan.cn/");
                ImageBackendingUtils.qrcodeDraw(image, template);
                continue;
            }
            if ("d-text".equalsIgnoreCase(shapeType)) {
                String name = template.getDesc();
                if (goods.containsKey(name)) {

                    Object obj = goods.get(name);

                    String value = obj == null ? " " : String.valueOf(obj);

                    String text = template.getText();
                    // 替换商品内容
                    text = text.replaceAll("\\{\\{.+}}", value);

                    template.setText(text);
                }
                ImageBackendingUtils.textDraw(image, template);
            }
        }
    }

    /**
     * @param object 绘图JSON对象
     * @return 动态属性
     */
    public static List<EmbeddedRegion> json2templates(JSONObject object) {

        if (object == null || object.isEmpty()) {
            return new ArrayList<>();
        }

        if (!object.containsKey("templateList")) {
            return new ArrayList<>();
        }
        //  读取图形信息
        List<EmbeddedRegion> templates = object.getObject("templateList", new TypeReference<List<EmbeddedRegion>>() {
        });

        templates = templates.stream().sorted(Comparator.comparingInt(EmbeddedRegion::getZOrder)).collect(Collectors.toList());

        return templates.stream().filter(t -> "d-text".equalsIgnoreCase(t.getShapeClass()) || "d-qrcode".equalsIgnoreCase(t.getShapeClass()) || "d-barcode".equalsIgnoreCase(t.getShapeClass())).collect(Collectors.toList());
    }

    /**
     * 根据json描述绘制图片
     *
     * @param object  模板信息
     * @param dynamic 是否生成动态模板[默认值]
     * @return 返回图片信息
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static BufferedImage json2image(JSONObject object, boolean dynamic) throws NoSuchFieldException, IllegalAccessException, IOException, WriterException {
        if (object == null || object.isEmpty()) {
            throw new CustomException("接收到的JSON为空");
        }
        if (!(object.containsKey("stage") && object.containsKey("templateList"))) {
            throw new CustomException("JSON中没有绘制信息");
        }

        JSONObject stage = object.getJSONObject("stage");

        int width = stage.getIntValue("w");
        int height = stage.getIntValue("h");
        // 设备颜色
        String deviceColor = stage.getString("deviceColor");
        //  创建画布
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_BGR);
        //  创建画笔
        Graphics2D g2d = image.createGraphics();
        //  填充底色
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        //  读取图形信息
        List<EmbeddedRegion> templates = object.getObject("templateList", new TypeReference<List<EmbeddedRegion>>() {
        });

        templates = templates.stream().sorted(Comparator.comparingInt(EmbeddedRegion::getZOrder)).collect(Collectors.toList());

        String shapeType;
        for (EmbeddedRegion template : templates) {
            shapeType = template.getShapeClass();
            // 矩形
            if ("rect".equalsIgnoreCase(shapeType)) {
                ImageBackendingUtils.shapeDraw(image, template);
                continue;
            }
            // 文本
            if ("text".equalsIgnoreCase(shapeType)) {
                ImageBackendingUtils.textDraw(image, template);
                continue;
            }
            // 静态条形码
            if ("barcode".equalsIgnoreCase(shapeType)) {
                template.setText("http://www.xl-scan.cn/");
                ImageBackendingUtils.barcodeDraw(image, template);
                continue;
            }
            //  静态二维码
            if ("qrcode".equalsIgnoreCase(shapeType)) {
                template.setText("http://www.xl-scan.cn/");
                ImageBackendingUtils.qrcodeDraw(image, template);
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(shapeType)) {
                //  base64转字节
                BufferedImage read = decodeImage(template.getBase64());

                if (read == null) continue;
                //  图片分层
                BufferedImage buffered = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_BGR);
                if ("黑白红".equals(deviceColor)) {
                    floydSteinberg(read, buffered, PALETTE_BWR);
                } else {
                    floydSteinberg(read, buffered, "黑白黄".equals(deviceColor) ? PALETTE_BWY : PALETTE_BW);
                }

                //缩放图片
                Image img = buffered.getScaledInstance(template.getWidth(), template.getHeight(), Image.SCALE_SMOOTH);
                //  将图片绘制到画布中
                g2d.drawImage(img, template.getOffsetX(), template.getOffsetY(), null);
            }
        }

        if (dynamic) {
            List<EmbeddedRegion> collect = templates.stream().filter(t -> "d-text".equalsIgnoreCase(t.getShapeClass()) || "d-qrcode".equalsIgnoreCase(t.getShapeClass()) || "d-barcode".equalsIgnoreCase(t.getShapeClass())).collect(Collectors.toList());
            json2image(collect, new HashMap<>(), image);
        }

        // 释放画笔
        g2d.dispose();
        return image;
    }


    /**
     * 图片分层
     *
     * @param image 源图
     * @param type  颜色 0灰色  1黑白 2红白  3 黄白
     * @return 二值化后的图
     */
    public static BufferedImage extractImagePixels(BufferedImage image, int type) {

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

        // 降噪
/*        if (type == 1) {
            for (int i = 3; i < width; i += 3) {
                for (int j = 3; j < height; j += 3) {
                    // 黑点个数
                    int count = 0;
                    // 计算黑点个数
                    for (int x = i - 3; (x < i + 3) && (x < width); x++) {
                        for (int y = j - 3; (y < j + 3) && (y < height); y++) {
                            int pixel = cache.getRGB(x, y);
                            int rx = (pixel >> 16) & 0xff;
                            int gx = (pixel >> 8) & 0xff;
                            int bx = pixel & 0xff;
                            // 黑点
                            if (findNearestColor(new RGBTriple(rx, gx, bx), new RGBTriple[]{new RGBTriple(0, 0, 0), new RGBTriple(255, 255, 255)}) == 0)
                                count++;
                        }
                    }

                    for (int x = i - 3; (x < i + 3) && (x < width); x++) {
                        for (int y = j - 3; (y < j + 3) && (y < height); y++) {

                            if (count < 3) {
                                cache.setRGB(x, y, (255 << 24) | (255 << 16) | (255 << 8) | 255);
                            }

                        }
                    }

                }
            }
        }*/
        return cache;
    }

    /**
     * @param image  图片信息
     * @param type   图片类型
     * @param degree 翻转度数
     * @return 图片访问路径
     */
    public static String imageToUrl(BufferedImage image, String type, String ip, int degree, String name) {
        type = StrUtil.isEmpty(type) ? IMAGE_FORMAT : type;
        String pre = VanvConfig.getProfile();

        StringBuilder builder = new StringBuilder();
        try {
            // 翻转
            image = (BufferedImage) ImgUtil.rotate(image, degree);
            // 抖动处理
            floydSteinberg(image, image, PALETTE_BWR);
            //  黑白
            BufferedImage bw = extractImagePixels(image, 1);
            //  红白
            BufferedImage rw = extractImagePixels(image, 2);
            // 文件目录
            String dir = String.format("%s/%s/", VanvConfig.getUploadPath(), DateUtils.datePath());
            FileUtil.mkdir(dir);

            // 文件名
            String firstName = name == null ? IdUtil.fastUUID() : name;
            for (int i = 0; i < 2; i++) {
                String fileName = String.format("%s_%d.%s", firstName, i + 1, type);
                File file = FileUtil.touch(dir, fileName);
                ImageIO.write(i == 0 ? bw : rw, type, file);
                builder.append(ip)
                        .append(Constants.RESOURCE_PREFIX)
                        .append(dir.replace(pre, ""))
                        .append(fileName)
                        .append("#");
            }
            // 移除末尾的#号
            return builder.substring(0, builder.length() - 1);

        } catch (IOException e) {
            log.error("图片拆分写入错误", e);
            throw new CustomException("图片写入拆分错误");
        }
    }

    /**
     * @param imageUrl 图片网络地址
     * @param type     图片类型
     * @param degree   翻转度数
     * @return 图片访问路径
     */
    public static String imageToUrl(String imageUrl, String type, String ip, int degree, String name) {
        // 确保是有效的URL路径
        if (StrUtil.isNotEmpty(imageUrl) || imageUrl.startsWith("http")) {
            try {
                return imageToUrl(ImageIO.read(new URL(imageUrl)), type, ip, degree, name);
            } catch (IOException e) {
                log.error("URL转图片错误", e);
                throw new CustomException("URL转图片错误");
            }
        }
        return "";
    }

    /**
     * @param image 图片信息
     * @return
     * @Description 保存图片
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static String imageToUrl(BufferedImage image) throws IOException {
        String datePath = DateUtils.datePath();
        String url = String.format("/upload/%s/%s.bmp", datePath, IdUtil.fastUUID());
        // 创建目录
        FileUtil.mkdir(String.format("%s/%s", VanvConfig.getUploadPath(), datePath));
        ImageIO.write(image, "bmp", new File(String.format("%s%s", VanvConfig.getProfile(), url)));
        return String.format("/profile%s", url);
    }

    /**
     * base64 转BufferImage
     *
     * @param base64 图片信息
     * @return
     */
    public static BufferedImage decodeImage(String base64) {

        if (base64 == null) return null;

        if (base64.startsWith("data:image")) {
            base64 = base64.substring(base64.indexOf(",") + 1);
        }

        // 解码
        byte[] decode = Base64.getDecoder().decode(base64);

        // 字节转流
        try {
            return ImageIO.read(new ByteArrayInputStream(decode));
        } catch (IOException e) {
            log.error("图片[base64]解码失败", e);
            return null;
        }
    }

}
