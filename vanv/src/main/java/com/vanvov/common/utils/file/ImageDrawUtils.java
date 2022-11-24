package com.vanvov.common.utils.file;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.bo.EptGoodsFields;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate:2022/11/24 8:49
 * @description:
 */
@Slf4j
public class ImageDrawUtils {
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
     *
     */
    public final static int PALETTE_WR = 3;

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
     * @param object 源数据
     * @return 返回图片信息
     * @Description 根据json描述绘制图片
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static BufferedImage json2image(JSONObject object, EptGoodsFields goods) throws NoSuchFieldException, IllegalAccessException, IOException, WriterException, InvocationTargetException {

        if (object == null || object.isEmpty()) {
            throw new CustomException("接收到的JSON为空");
        }
        if (!(object.containsKey("stage") && object.containsKey("templateList"))) {
            throw new CustomException("JSON中没有绘制信息");
        }

        goods = goods == null ? new EptGoodsFields() : goods;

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
        java.util.List<EmbeddedRegion> templates = object.getObject("templateList", new TypeReference<List<EmbeddedRegion>>() {
        });
        templates = templates.stream().sorted(Comparator.comparingInt(EmbeddedRegion::getZOrder)).collect(Collectors.toList());

        IEptGoodsFieldService service = SpringUtils.getBean(IEptGoodsFieldService.class);
        IEptGoodsExpandService expandService = SpringUtils.getBean(IEptGoodsExpandService.class);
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
            // 条形码
            if (shapeType.contains("barcode")) {
                if ("d-barcode".equalsIgnoreCase(shapeType)) {
                    String code = goods.getBarCode();
                    template.setText(StrUtil.isNotEmpty(code) ? code : "http://www.xl-scan.cn/");
                }
                ImageBackendingUtils.barcodeDraw(image, template);
                continue;
            }
            //  二维码
            if (shapeType.contains("qrcode")) {
                if ("d-qrcode".equalsIgnoreCase(shapeType)) {
                    String url = goods.getQrcodeUrl();
                    template.setText(StrUtil.isNotEmpty(url) ? url : "http://www.xl-scan.cn/");
                }
                ImageBackendingUtils.qrcodeDraw(image, template);
                continue;
            }
            if ("d-text".equalsIgnoreCase(shapeType)) {

                // todo
/*                String attrName = template.getFieldCode();
                String methodLastName = attrName.split("")[0];
                String methodName = "get" + attrName.replaceFirst(methodLastName, methodLastName.toUpperCase());

                String str = "";
                Method method = ReflectUtil.getMethodByName(EptGoods.class, true, methodName);
                if (ObjectUtil.isNotNull(method)) {
                    str = (String) method.invoke(goods);
                } else {
                    EptGoodsField field = service.getOne(new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getFieldCode, methodLastName));
                }*/
                ImageBackendingUtils.textDraw(image, template);
                continue;
            }
            // 图片
            if ("image".equalsIgnoreCase(shapeType)) {
                //  base64转字节
                String base64 = template.getBase64();
                if (base64.contains("data:image")) {
                    base64 = base64.substring(base64.indexOf(",") + 1);
                }
                base64 = base64.replace("\r\n", "");
                byte[] decode = Base64.getDecoder().decode(base64);
                // 字节转流
                BufferedImage read = ImageIO.read(new ByteArrayInputStream(decode));
                //  图片分层
                BufferedImage buffered = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_BGR);
                if ("黑白红".equals(deviceColor)) {
                    floydSteinberg(read, buffered, PALETTE_BWR);
                } else {
                    floydSteinberg(read, buffered, "黑白黄".equals(deviceColor) ? PALETTE_BWY : PALETTE_BW);
                }
                //  缩放图片
                Image img = buffered.getScaledInstance(template.getWidth(), template.getHeight(), Image.SCALE_AREA_AVERAGING);
                //  将图片绘制到画布中
                g2d.drawImage(img, template.getOffsetX(), template.getOffsetY(), null);
            }
        }
        // 释放画笔
        g2d.dispose();
        return image;
    }

    /**
     * 图片分层
     *
     * @param image 源图
     * @param type  消除色   0红色  1黑色
     * @return 二值化后的图
     */
    private static BufferedImage extractImagePixels(BufferedImage image, int type) {

        BufferedImage cache = ImgUtil.copyImage(image, BufferedImage.TYPE_INT_RGB);

        Color color = type == 0 ? Color.RED : Color.BLACK;
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                Color pixel = ImgUtil.getColor(image.getRGB(i, j));
                if (color.equals(pixel)) {
                    cache.setRGB(i, j, Color.WHITE.getRGB());
                }
            }
        }

        return cache;
    }

    /**
     * @param imageURL  源图片
     * @param imageType 格式
     */
    public static String imageToBase64(String imageURL, String imageType) {
        return imageToBase64(imageURL, imageType, false, 0);
    }

    /**
     * @param imageURL  源图片
     * @param imageType 格式
     * @param rotate    是否旋转
     * @param degree    旋转角度
     * @return
     */
    public static String imageToBase64(String imageURL, String imageType, boolean rotate, int degree) {
        try {
            // 载入图片
            BufferedImage read = ImageIO.read(new URL(imageURL));
            // 图像翻转
            if (rotate) {
                read = (BufferedImage) ImgUtil.rotate(read, degree);
            }
            //  红白
            BufferedImage rw = extractImagePixels(read, 0);
            //  黑白
            BufferedImage bw = extractImagePixels(read, 1);

            ImageIO.write(read, imageType, new File("d:/temp/image/原图.bmp"));

            ImageIO.write(rw, imageType, new File("d:/temp/image/红白.bmp"));

            ImageIO.write(bw, imageType, new File("d:/temp/image/黑白.bmp"));

            return ImgUtil.toBase64DataUri(rw, imageType) + "#" + ImgUtil.toBase64DataUri(bw, imageType);
        } catch (IOException e) {
            log.error("错误", e);
            throw new CustomException("URL转base64错误");
        }
    }

    /**
     * @param image 图片信息
     * @return
     * @Description 保存图片
     * @author HuangYongLang
     * @date 2022/11/23
     */
    public static String writeImage(BufferedImage image) throws IOException {
        String url = String.format("/upload/%s/%s.bmp", DateUtils.datePath(), IdUtil.fastUUID());
        ImageIO.write(image, "bmp", new File(String.format("%s%s", VanvConfig.getProfile(), url)));
        return String.format("/profile%s", url);
    }

}
