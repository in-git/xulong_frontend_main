package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 文件信息
 * @date 2024/7/3
 */
@Getter
@Setter
@ToString
public final class ObjectMeta {
    /**
     * URL
     */
    private String url;
    /**
     * 文件md5
     */
    private String md5;
    /**
     * 文件长度
     */
    private long length;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 时长
     */
    private int second;
}
