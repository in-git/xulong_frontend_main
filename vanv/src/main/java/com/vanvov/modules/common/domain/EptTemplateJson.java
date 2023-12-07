package com.vanvov.modules.common.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 模板数据
 * @date 2022/12/14
 */
@NoArgsConstructor
@Data
public class EptTemplateJson {
    /**
     * 绘制元素
     */
    @JsonProperty("templateList")
    private List<EptAttribute> attributes;
    /**
     * 画布
     */
    @JsonProperty("stage")
    private EptCanvas stage;

    public List<EptAttribute> getAttributes() {
        return stage.getSubs() == null || stage.getSubs().isEmpty() ? attributes : Collections.emptyList();
    }
}