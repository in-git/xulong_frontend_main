package com.vanvov.modules.common.service;

import java.io.InputStream;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 首页统计
 * @date 2023/3/14
 */
public interface HomeService {
    /**
     * 首页统计数据
     *
     * @param type 0 所有 1 当天 2 24小时以内
     */
    Map<String, Object> homeState(String type);

    /**
     * 获取云存储Token
     */
    Map<String, String> ossToken() throws Exception;

    /**
     * 国际化文本翻译
     *
     * @param in 文件
     */
    boolean parseI18n(InputStream in);

    /**
     * 网关序号分配
     */
    void belongNetwork();
}