package com.vanvov.system.controller.common;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import com.google.code.kaptcha.Producer;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.framework.config.properties.CaptchaProperties;
import com.vanvov.modules.common.annotation.SuccessHandle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 验证码操作处理
 *
 * @author Lion Li
 */
@RestController
public class CaptchaController {
    @Autowired
    private RedisCache redisCache;

    @Autowired
    private CaptchaProperties captchaProperties;

    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    /**
     * 生成验证码
     */
    @SuccessHandle
    @GetMapping("/captchaImage")
    public Object getCode() {
        Map<String, Object> ajax = new HashMap<>();
        Boolean enabled = captchaProperties.getEnabled();
        ajax.put("enabled", enabled);
        if (!enabled) return ajax;
        // 保存验证码信息
        String uuid = IdUtil.simpleUUID();
        String verifyKey = RedisKey.CAPTCHA_CODE_KEY + uuid;
        ajax.put("uuid", uuid);
        Producer producer;
        // 生成验证码
        if ("char".equalsIgnoreCase(captchaProperties.getType())) {
            producer = captchaProducer;
        } else {
            producer = captchaProducerMath;
        }
        String text = producer.createText();
        redisCache.setCacheObject(verifyKey, text, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        BufferedImage image = producer.createImage(text);
        ajax.put("img", ImgUtil.toBase64DataUri(image, "jpeg"));
        return ajax;
    }
}