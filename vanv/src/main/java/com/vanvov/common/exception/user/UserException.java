package com.vanvov.common.exception.user;

import com.vanvov.common.exception.BaseException;

/**
 * 用户信息异常类
 *
 * @author vanv
 */
public class UserException extends BaseException {
    private static final long serialVersionUID = 1L;

    public UserException(String i18n, Object[] args) {
        super("user", i18n, args, null);
    }
}