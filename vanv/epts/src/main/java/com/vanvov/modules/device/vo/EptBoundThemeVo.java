package com.vanvov.modules.device.vo;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.domain.EptThemeAssembly;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/6/19
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class EptBoundThemeVo {
    /**
     * 设备ID
     */
    private String mediaId;

    /**
     * 主题ID
     */
    private Long themeId;

    /**
     * 关联商品
     */
    @JSONField(name = "goodsList")
    @JsonProperty("goodsList")
    private JSONArray ref;
}
