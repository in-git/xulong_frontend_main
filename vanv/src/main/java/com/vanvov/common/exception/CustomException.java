package com.vanvov.common.exception;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 自定义异常
 * @date 2023/1/10
 */
public class CustomException extends RuntimeException {
    private final String module;

    public CustomException(String module, String message, Throwable e) {
        super(message, e);
        this.module = module;
    }

    public CustomException(String message, Throwable e) {
        this(null, message, e);
    }

    public CustomException(String module, String message) {
        super(message);
        this.module = module;
    }

    public CustomException(String message) {
        this(null, message);
    }


    @Override
    public String getMessage() {
        if (module == null || module.length() == 0) return super.getMessage();
        return module + ":" + super.getMessage();
    }
}
