package com.vanvov.common.exception.file;

import com.vanvov.common.utils.MessageUtils;

/**
 * 文件名称超长限制异常类
 *
 * @author vanv
 */
public class FileNameLengthLimitExceededException extends FileException
{
    private static final long serialVersionUID = 1L;

    public FileNameLengthLimitExceededException(int defaultFileNameLength)
    {
        super(MessageUtils.message("upload.filename.exceed.length"), new Object[] { defaultFileNameLength });
    }
}
