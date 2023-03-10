package com.vanvov.modules.template.json;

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
    @JsonProperty("templateList")
    private List<EptElement> templateList;
    /**
     * 画布
     */
    @JsonProperty("stage")
    private EptCanvas stage;
}
