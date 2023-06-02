package com.vanvov.mqtt.client;

import lombok.Getter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/2
 */
@Getter
public class AnnularContainer<T> {
    private final T object;
    private AnnularContainer<T> next;

    public AnnularContainer(T object) {
        this.object = object;
    }

    public void next(AnnularContainer<T> container) {
        this.next = container;
    }

}
