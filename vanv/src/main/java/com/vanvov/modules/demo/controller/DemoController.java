package com.vanvov.modules.demo.controller;

import cn.hutool.core.img.ImgUtil;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.utils.file.ImageDrawUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 9:58
 * @description:
 */
@RestController
@RequestMapping("/demo")
public class DemoController {

    @PostMapping("/image")
    public AjaxResult demo(String str) throws IOException {

        BufferedImage image = ImageDrawUtils.baseToBuffer(str);

        if (image == null) return AjaxResult.error("无效的图片");

        BufferedImage buffer = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        ImageDrawUtils.floydSteinberg(image, buffer, ImageDrawUtils.PALETTE_BWR);

        String bmp = ImgUtil.toBase64DataUri(buffer, "bmp");

        return AjaxResult.success("SUCCESS", bmp);
    }

}
