package com.vanvov.common.exception;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 异常文本国际化
 * @date 2023/1/10
 */
public class CustomI18nException extends RuntimeException {
    private final Object[] args;

    public CustomI18nException(String i18n, Throwable e, Object... args) {
        super(i18n, e);
        this.args = args;
    }

    public CustomI18nException(String i18n, Object... args) {
        super(i18n);
        this.args = args;
    }

    public CustomI18nException(Throwable e, Object... args) {
        this("sys.operate.failed", args, e);
    }

    public CustomI18nException(Object... args) {
        this("sys.operate.failed", args);
    }

    public Object[] getArgs() {
        return args;
    }
}