package com.vanvov.modules.common.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/13
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EptRenderResult {
    /**
     * 预览
     */
    private String src;
    /**
     * 下发
     */
    private String photo;
}
