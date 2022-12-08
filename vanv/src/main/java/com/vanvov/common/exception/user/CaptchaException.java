package com.vanvov.common.exception.user;

import com.vanvov.common.utils.MessageUtils;

/**
 * 验证码错误异常类
 *
 * @author vanv
 */
public class CaptchaException extends UserException {
    private static final long serialVersionUID = 1L;

    public CaptchaException() {
        super(MessageUtils.message("user.jcaptcha.error"), null);
    }
}
