package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/4/17
 */
@Getter
@ToString
public final class Similar<T> {
    private final T key;

    private final double value;

    public Similar(T key, double value) {
        this.key = key;
        this.value = value;
    }
}
