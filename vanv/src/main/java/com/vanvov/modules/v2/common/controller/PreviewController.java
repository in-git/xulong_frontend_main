package com.vanvov.modules.v2.common.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 14:07
 * @description: 图片处理
 */
@Deprecated
@RestController
@RequestMapping("/v2/image")
public class PreviewController {
    @SuccessHandle
    @PostMapping("/floyd")
    public Object floydView(@RequestBody JSONObject data) {
        if (data == null || data.isEmpty() || StringUtils.isBlank(data.getString("str"))) {
            throw new CustomException("upload data not be null");
        }
        BufferedImage image = ImageDrawUtils.drawImageByBase64(data.getString("str"));

        BufferedImage buffer = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        ImageDrawUtils.floydSteinberg(image, buffer, ImageDrawUtils.PALETTE_BWR);

        return ImgUtil.toBase64DataUri(buffer, "bmp");
    }

}
