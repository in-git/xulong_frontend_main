package com.vanvov.common.exception;

import com.vanvov.common.utils.MessageUtils;

import java.util.Optional;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 异常文本国际化
 * @date 2023/1/10
 */
public class CustomI18nException extends CustomException {
    public CustomI18nException(String i18n, Throwable e, Object... args) {
        super(MessageUtils.message(Optional.ofNullable(i18n).orElse("sys.unknown.error"), args), e);
    }

    public CustomI18nException(String i18n, Object... args) {
        super(MessageUtils.message(Optional.ofNullable(i18n).orElse("sys.unknown.error"), args));
    }
}