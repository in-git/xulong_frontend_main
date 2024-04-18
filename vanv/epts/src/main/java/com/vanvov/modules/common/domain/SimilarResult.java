package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/4/18
 */

@Getter
@ToString
public final class SimilarResult<T> {
    private final String name;

    private final Set<T> image;

    private final Set<T> video;

    public SimilarResult(String name) {
        this.name = name;
        this.image = new HashSet<>();
        this.video = new HashSet<>();
    }

    public void appendImage(T t) {
        image.add(t);
    }

    public void appendVideo(T t) {
        video.add(t);
    }

    @JsonIgnore
    @JSONField(serialize = false)
    public boolean isNotEmpty() {
        return !image.isEmpty() || !video.isEmpty();
    }
}
