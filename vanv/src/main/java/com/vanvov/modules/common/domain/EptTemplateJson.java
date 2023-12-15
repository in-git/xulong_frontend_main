package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    @Deprecated
    @JsonProperty("templateList")
    private List<EptAttribute> attributes;

    /**
     * 画布
     */
    @JSONField(name = "stage")
    @JsonProperty("stage")
    private EptTemplateSubs stage;
}