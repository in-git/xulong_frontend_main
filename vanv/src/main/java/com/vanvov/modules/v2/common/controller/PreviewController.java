package com.vanvov.modules.v2.common.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.utils.file.ImageDrawUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 14:07
 * @description: 图片处理
 */

@RestController
@RequestMapping("/v2/image")
public class PreviewController {

    @PostMapping("/floyd")
    public AjaxResult<String> floydView(@RequestBody JSONObject data) throws IOException {

        if (data == null || data.isEmpty() || StrUtil.isEmpty(data.getString("str"))) {
            return AjaxResult.error("上传数据为空", null);
        }

        BufferedImage image = ImageDrawUtils.decodeImage(data.getString("str"));

        if (image == null) return AjaxResult.error("无效的图片", null);

        BufferedImage buffer = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        ImageDrawUtils.floydSteinberg(image, buffer, ImageDrawUtils.PALETTE_BWR);

        String bmp = ImgUtil.toBase64DataUri(buffer, "bmp");

        return AjaxResult.success("SUCCESS", bmp);
    }

}
