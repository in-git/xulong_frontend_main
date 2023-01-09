package com.vanvov.common.exception.file;

import com.vanvov.common.exception.BaseException;

/**
 * 文件信息异常类
 *
 * @author vanv
 */
public class FileException extends BaseException {
    private static final long serialVersionUID = 1L;

    public FileException(String i18n, Object[] args) {
        super("file", i18n, args, null);
    }

}
