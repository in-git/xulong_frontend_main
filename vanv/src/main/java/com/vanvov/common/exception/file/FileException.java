package com.vanvov.common.exception.file;

import com.vanvov.common.exception.CustomI18nException;

/**
 * 文件信息异常类
 *
 * @author vanv
 */
public class FileException extends CustomI18nException {
    private static final long serialVersionUID = 1L;

    public FileException(String i18n, Object[] args) {
        super("FILE", i18n, args);
    }
}
