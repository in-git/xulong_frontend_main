package com.vanvov.common.exception.user;

import com.vanvov.common.utils.MessageUtils;

/**
 * 验证码失效异常类
 *
 * @author vanv
 */
public class CaptchaExpireException extends UserException {
    private static final long serialVersionUID = 1L;

    public CaptchaExpireException() {
        super(MessageUtils.message("user.jcaptcha.expire"), null);
    }
}
