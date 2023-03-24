package com.vanvov.modules.common.service;

import java.io.InputStream;
import java.util.List;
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
     */
    Map<String, Object> homeState();

    /**
     * 映射语言文本
     *
     * @param in 文件
     */
    List<Map<String, String>> parseLanguage(InputStream in);
}