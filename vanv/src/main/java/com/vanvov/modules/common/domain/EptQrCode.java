package com.vanvov.modules.common.domain;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/14
 */
@Deprecated
@NoArgsConstructor
@Data
public class EptQrCode {
    /**
     * 内容
     */
    @JSONField(name = "text")
    @JsonProperty("text")
    private String context;
    /**
     * 背景色
     */
    @JSONField(name = "bgcolor")
    @JsonProperty("bgcolor")
    private String bgColor;
    /**
     * 前景色
     */
    @JSONField(name = "textColor")
    @JsonProperty("textColor")
    private String fwColor;
    /**
     * 边长/大小
     */
    @JSONField(name = "size")
    @JsonProperty("size")
    private int size;
}
