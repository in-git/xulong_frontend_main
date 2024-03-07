package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/10/25
 */

@Getter
@ToString
public class EasyI18nColumn {
    /**
     * 排序
     */
    private final Integer sort;
    /**
     * 字段名称
     */
    private final String name;
    /**
     * i18n
     */
    private final String i18n;

    public EasyI18nColumn(Integer index, String i18n, String name) {
        this.sort = index;
        this.i18n = i18n;
        this.name = name;
    }
}