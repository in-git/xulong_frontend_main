package com.vanvov.common.exception.file;

import com.vanvov.common.utils.MessageUtils;

/**
 * 文件名大小限制异常类
 *
 * @author vanv
 */
public class FileSizeLimitExceededException extends FileException
{
    private static final long serialVersionUID = 1L;

    public FileSizeLimitExceededException(long defaultMaxSize)
    {
        super(MessageUtils.message("upload.exceed.maxSize"), new Object[] { defaultMaxSize });
    }
}
