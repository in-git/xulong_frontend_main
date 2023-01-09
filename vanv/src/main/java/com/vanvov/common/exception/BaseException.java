package com.vanvov.common.exception;

import com.vanvov.common.utils.MessageUtils;
import lombok.Getter;

import java.util.Optional;

/**
 * 基础异常
 *
 * @author vanv
 */
public class BaseException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /**
     * 模块名称
     */
    @Getter
    private final String module;

    /**
     * i18n
     */
    private final String i18n;

    /**
     * 错误码对应的参数
     */
    private final Object[] args;

    /**
     * 错误消息
     */
    private final String defaultMessage;

    public BaseException(String module, String i18n, Object[] args, String defaultMessage) {
        this.module = module;
        this.i18n = i18n;
        this.args = args;
        this.defaultMessage = defaultMessage;
    }

    public BaseException(String module, String i18n, Object[] args) {
        this(module, i18n, args, null);
    }

    public BaseException(String module, String defaultMessage) {
        this(module, null, null, defaultMessage);
    }

    public BaseException(String i18n, Object[] args) {
        this(null, i18n, args, null);
    }

    public BaseException(String defaultMessage) {
        this(null, null, null, defaultMessage);
    }

    @Override
    public String getMessage() {
        return Optional.ofNullable(i18n).map(t -> MessageUtils.message(t, args)).orElse(defaultMessage);
    }
}
