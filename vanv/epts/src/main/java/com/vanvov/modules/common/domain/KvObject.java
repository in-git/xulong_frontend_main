package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/4/23
 */
@ToString
@Getter
public final class KvObject<K, V> {

    private final K id;

    private final V name;

    public KvObject(K id, V msg) {
        this.id = id;
        this.name = msg;
    }
}
