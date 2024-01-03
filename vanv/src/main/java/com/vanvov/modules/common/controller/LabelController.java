package com.vanvov.modules.common.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.utils.ip.AddressUtils;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/4/10
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/sunlux/esl")
public class LabelController {
    private final IEptPriceTagService iEptPriceTagService;

    private final IModuleService moduleService;

    /**
     * MQTT注册
     */
    @SneakyThrows
    @GetMapping(value = "mqtt/register")
    public void register(HttpServletResponse resp, @RequestParam("appid") String id, @RequestParam("sn") String client, Long ts, @RequestParam("sign") String sign) {
        JSONObject object = new JSONObject();
        object.put("State", "Done");
        object.put("Message", "SUCCESS");
        object.put("Number", "");

        JSONObject data = new JSONObject();
        String ip = "false".equals(System.getProperty("ipv4", "false")) ? AddressUtils.getHostIp() : AddressUtils.getHostIPv4();
        data.put("mqtthost", ip);
        data.put("mqttport", "1883");
        data.put("username", "sunlux_lcd");
        data.put("password", "430490");
        data.put("client_id", "LCD_" + id);
        data.put("topic", "/epts/s2c/" + id + "/LCD");

        object.put("Data", data);
        byte[] bytes = JSON.toJSONBytes(object);
        resp.reset();
        resp.addHeader("Content-Length", "" + bytes.length);
        resp.setHeader("Connection", "keep-alive");
        resp.setContentType("application/octet-stream;charset=UTF-8");
        resp.getOutputStream().write(bytes);

        log.debug("{},{},{},{},{}", ts, sign, id, client, object);
    }


    /**
     * 价签详情
     */
    @SneakyThrows
    @GetMapping(value = "item/fetch")
    public void fetch(HttpServletResponse resp, @RequestParam("appid") String id, @RequestParam("clientid") String client, @RequestParam(name = "version", required = false) String version, @RequestParam(name = "protocol", required = false) String proto, @RequestParam("nlast") Integer nlast, Long ts, @RequestParam("sign") String sign) {
        JSONObject object = new JSONObject();
        object.put("State", "Done");
        object.put("Message", "GET SUCCESS");
        object.put("Number", "");
        object.put("Level", 0);
        object.put("ErrorColumn", null);

        JSONObject data = new JSONObject();
        data.put("Id", client);
        data.put("ItemCode", id);
        data.put("ItemName", "RGB LCD");
        data.put("Nlast", nlast);
        // 设置LCD为在线状态
        LambdaUpdateWrapper<EptPriceTag> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getLastOnlineTime, LocalDateTime.now()).eq(EptPriceTag::getTagCode, id);
        if (iEptPriceTagService.update(wrapper)) {
            // 更新成功后读取价签数据
            EptPriceTag tag = iEptPriceTagService.getOne(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTagCode, id));
            // 对比价签数据版本
            try {
                if (!tag.getNLast().equals(nlast)) {
                    // URL前缀
                    String prefixUrl = VanvConfig.getHttpPre();
                    // 模版数据
                    EptTemplateSubs subs = moduleService.readCacheTemplate(tag.getTemplateId(), t -> t.getObject("stage", EptTemplateSubs.class));
                    // 处理视频
                    List<EptAttribute> attributes = (subs.getAttributes() == null || subs.getAttributes().isEmpty()) ? (subs.getSubs().get(0).getAttributes()) : subs.getAttributes();
                    EptAttribute attr = attributes.stream().filter(t -> "video".equals(t.getType())).findFirst().orElse(null);
                    // 背景图片名称
                    String pictureName = "";
                    // 背景图链接
                    String pictureUrl = "";
                    // 背景图MD5
                    String pictureMD5 = "";
                    // 背景图高度
                    int bgHeight = subs.getHeight();
                    // 背景图纵轴偏移量
                    int offsetY = 0;
                    // 背景图
                    String iUrl = tag.getImgSrc();
                    // 有视频组件
                    JSONObject video = new JSONObject();
                    if (attr != null) {
                        // 距离顶部距离
                        int tMargin = attr.getY();
                        // 距离底部距离
                        int bMargin = bgHeight - attr.getY() - attr.getHeight();
                        // 全屏,移除屏幕外
                        if (attr.getY() == 0 && attr.getHeight() >= bgHeight) {
                            offsetY = subs.getHeight();
                        } else {
                            // 提取图片名称
                            String[] strings = iUrl.split("/");
                            pictureName = strings[strings.length - 1];
                            // 从顶部开始裁剪
                            if (tMargin > bMargin) {
                                bgHeight = tMargin;
                            } else {
                                offsetY = bgHeight - bMargin;
                                bgHeight = bMargin;
                            }
                            // 裁剪背景图片
                            BufferedImage image = ImageIO.read(new URL(prefixUrl + iUrl));
                            BufferedImage cache = new BufferedImage(image.getWidth(), bgHeight, BufferedImage.TYPE_INT_RGB);
                            for (int i = 0; i < cache.getWidth(); i++) {
                                for (int j = 0; j < cache.getHeight(); j++) {
                                    int rgb = image.getRGB(i, j + offsetY);
                                    cache.setRGB(i, j, rgb);
                                }
                            }
                            pictureUrl = iUrl.replace(pictureName, "NEW_" + pictureName);
                            pictureName = "NEW_" + pictureName;
                            ImageIO.write(cache, ImageDrawUtils.IMAGE_JPEG_FORMAT, new File(VanvConfig.getProfile() + pictureUrl));
                            // 计算背景图片的MD5
                            pictureMD5 = DigestUtils.md5Hex(new FileInputStream(VanvConfig.getProfile() + pictureUrl));
                        }

                        // 视频地址
                        String vUrl = attr.getImg();
                        if (StringUtils.isNotBlank(vUrl)) {
                            String[] vStrings = vUrl.split("/");
                            // 视频名称
                            String filename = vStrings[vStrings.length - 1];
                            // 视频经过转码
                            if (!filename.endsWith(".mp4") && !filename.endsWith(".MP4")) {
                                String tFilename = filename;
                                // 新的视频名称
                                filename = FileUtils.prefixName(tFilename) + ".mp4";
                                vUrl = vUrl.replace(tFilename, filename);
                            }
                            video.put("X", attr.getX());
                            video.put("Y", attr.getY());
                            video.put("Width", attr.getWidth());
                            video.put("Height", attr.getHeight());

                            JSONArray videoList = new JSONArray();
                            JSONObject t = new JSONObject();
                            t.put("VideoNo", 1);
                            t.put("VideoUrl", vUrl);
                            t.put("VideoName", filename);
                            t.put("VideoMD5", DigestUtils.md5Hex(new FileInputStream(VanvConfig.getCommonPath() + "/" + filename)));
                            videoList.add(t);

                            video.put("VideoList", videoList);
                            data.put("LabelVideo", video);
                            // 图片纵轴偏移
                            if ((attr.getY() + attr.getHeight()) >= subs.getHeight()) {
                                offsetY = subs.getHeight();
                            }
                        }
                    } else if (iUrl != null) {// 仅有背景图
                        pictureUrl = iUrl;
                        // 提取图片名称
                        String[] strings = iUrl.split("/");
                        pictureName = strings[strings.length - 1];
                        // 计算背景图片的MD5
                        pictureMD5 = DigestUtils.md5Hex(new FileInputStream(VanvConfig.getProfile() + pictureUrl));
                    }
                    JSONObject picture = new JSONObject();
                    picture.put("X", 0);
                    picture.put("Y", offsetY);
                    picture.put("Width", subs.getWidth());
                    picture.put("Height", bgHeight);
                    // 没有图片
                    if (pictureUrl.isEmpty()) {
                        pictureName = subs.getName() + ".jpeg";
                        File file = new File(VanvConfig.getDownloadPath() + "/" + pictureName);
                        if (!file.exists()) {
                            BufferedImage cache = new BufferedImage(subs.getWidth(), subs.getHeight(), BufferedImage.TYPE_INT_RGB);
                            ImageIO.write(cache, "jpeg", file);
                        }
                        pictureUrl = FileUtils.relativePath(file.getPath(), VanvConfig.getProfile());
                        // 计算背景图片的MD5
                        pictureMD5 = DigestUtils.md5Hex(new FileInputStream(file));
                    }
                    picture.put("PictureUrl", prefixUrl + pictureUrl);
                    picture.put("PictureName", pictureName);
                    picture.put("PictureMD5", pictureMD5);

                    data.put("LabelPicture", picture);
                    data.put("Nlast", tag.getNLast());

                    log.info("{},{},{},{},{},{}", ts, sign, id, client, nlast, object);
                }
            } catch (IOException e) {
                log.error("LCD DOWNLOAD ERROR", e);
            }
        }

        object.put("Data", data.toJSONString());

        byte[] bytes = JSON.toJSONBytes(object);
        resp.reset();
        resp.addHeader("Content-Length", "" + bytes.length);
        resp.setHeader("Connection", "keep-alive");
        resp.setContentType("application/octet-stream;charset=UTF-8");
        resp.getOutputStream().write(bytes);

        log.info("timestamp:{}, sign:{}, tagCode:{}, version:{}, proto:{}, client:{}, NLast:{}, {}", ts, sign, id, version, proto, client, nlast, object);
    }
}