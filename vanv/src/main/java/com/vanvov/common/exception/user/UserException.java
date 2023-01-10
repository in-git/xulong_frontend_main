package com.vanvov.common.exception.user;

import com.vanvov.common.exception.CustomI18nException;

/**
 * 用户信息异常类
 *
 * @author vanv
 */
public class UserException extends CustomI18nException {
    private static final long serialVersionUID = 1L;

    public UserException(String i18n, Object[] args) {
        super("USER", i18n, args);
    }
}