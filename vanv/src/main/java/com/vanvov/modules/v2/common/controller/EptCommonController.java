package com.vanvov.modules.v2.common.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.utils.FileUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 公共接口(兼容就版)
 * @date 2023/1/11
 */
@Deprecated
@RequiredArgsConstructor
@RestController
public class EptCommonController {
    /**
     * 图像抖动
     *
     * @param data json
     */
    @SuccessHandle
    @PostMapping("/v2/image/floyd")
    public Object floydView(@RequestBody JSONObject data) {
        if (data == null || data.isEmpty() || StringUtils.isBlank(data.getString("str"))) {
            throw new CustomException("upload data not be null");
        }
        BufferedImage image = ImageDrawUtils.drawImageByBase64(data.getString("str"));

        BufferedImage buffer = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        ImageDrawUtils.floydSteinberg(image, buffer, ImageDrawUtils.PALETTE_BWR);

        return ImgUtil.toBase64DataUri(buffer, "png");
    }

    @SuccessHandle
    @PostMapping("/common/upload")
    public Object upload(@NotNull MultipartFile file) {
        // 文件名称
        String format = FileUtils.suffixName(file.getOriginalFilename());
        File temp = FileUtils.touchFile(VanvConfig.getCommonPath(), file.getName(), format);
        try {
            file.transferTo(temp);
            return VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + FileUtils.relativePath(temp.getPath(), VanvConfig.getProfile());
        } catch (IOException e) {
            throw new CustomI18nException("upload.file.error", e);
        }
    }
}
