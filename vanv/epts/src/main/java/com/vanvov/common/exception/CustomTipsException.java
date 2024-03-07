package com.vanvov.common.exception;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/25
 */
public class CustomTipsException extends RuntimeException {
    public CustomTipsException(String message) {
        super(message);
    }
}