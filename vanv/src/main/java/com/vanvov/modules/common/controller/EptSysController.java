package com.vanvov.modules.common.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 系统接口
 * @date 2022/12/16
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/sys/api")
public class EptSysController {
    private final HomeService homeService;
    private final RedisCacheService redisCacheService;

    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle
    @PostMapping("language")
    public Object language(@NotNull(message = "file unable null") MultipartFile file) throws IOException {
        return homeService.parseLanguage(file.getInputStream());
    }

    /**
     * 通用上传接口
     *
     * @param file 文件
     */
    @SuccessHandle
    @PostMapping("upload")
    public Object uploadFile(@NotNull MultipartFile file) {
        // 文件名称
        String format = FileUtils.suffixName(file);
        UUID name = UUID.randomUUID();
        File temp = FileUtils.touchFile(VanvConfig.getCommonPath(), name, format);
        try {
            FileUtils.writeFile(temp.getParent(), name, format, file.getBytes());
            String relativePath = FileUtils.relativePath(temp.getPath(), VanvConfig.getProfile());
            return VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
        } catch (IOException e) {
            throw new CustomI18nException("upload.file.error", e);
        }
    }

    /**
     * 图像抖动
     *
     * @param data json
     */
    @SuccessHandle
    @PostMapping("floyd")
    public Object floydView(@RequestBody JSONObject data) {
        if (data == null || data.isEmpty() || StringUtils.isBlank(data.getString("str"))) {
            log.error("upload data not be null");
            return "#";
        }
        // 最大允许的大小
        BufferedImage image = ImageUtils.readImageSrc(data.getString("str"), 800);
        // 抖动颜色
        ShakeRGB.ShakeColor color = ShakeRGB.findShakeColor(data.getString("color"));
        int width = Optional.ofNullable(data.getInteger("width")).orElse(image.getWidth());
        int height = Optional.ofNullable(data.getInteger("height")).orElse(image.getHeight());
        // 图片缩放
        image = ImageUtils.imageScale(image, width, height);
        // 抖动
        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        ShakeRGB.floydSteinberg(image, cache, color);
        return ImgUtil.toBase64DataUri(cache, "bmp");
    }

    /**
     * 首页统计
     */
    @SuccessHandle
    @GetMapping("state")
    public Object homeState() {
        return homeService.homeState();
    }

    /**
     * @param keyword 键
     */
    @SuccessHandle
    @GetMapping("redis")
    public Object getRedis(String keyword) {
        if (StringUtils.isBlank(keyword)) return "";
        String value = redisCacheService.getObjectCache(RedisKey.CLIENT_REDIS + keyword);
        return value == null ? "" : value;
    }

    /**
     * @param keyword 键
     */
    @SuccessHandle
    @GetMapping("redis/{keyword}")
    public Object delRedis(@PathVariable("keyword") String keyword) {
        if (StringUtils.isBlank(keyword)) return false;
        redisCacheService.deleteObject(RedisKey.CLIENT_REDIS + keyword);
        return true;
    }

    /**
     * @param object 内容
     */
    @SuccessHandle
    @PostMapping("redis")
    public Object setRedis(@RequestBody JSONObject object) {
        String keyword = object.getString("keyword");
        if (StringUtils.isBlank(keyword)) return false;
        redisCacheService.setObjectCache(RedisKey.CLIENT_REDIS + keyword, object.getString("content"));
        return true;
    }
}