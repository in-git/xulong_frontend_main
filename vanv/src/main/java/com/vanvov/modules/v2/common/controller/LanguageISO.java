package com.vanvov.modules.v2.common.controller;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/16
 */
@Data
@Component
@ConfigurationProperties(prefix = "languages")
public class LanguageISO {
    private List<ISO> values;

    public Map<String, String> getISOList() {
        return values.stream().collect(Collectors.toMap(ISO::getName, ISO::getIso, (v1, v2) -> v2));
    }
}

@Data
class ISO {
    private String name;
    private String iso;
}
