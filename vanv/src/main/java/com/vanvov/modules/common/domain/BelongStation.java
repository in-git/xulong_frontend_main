package com.vanvov.modules.common.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/2/29
 */
@AllArgsConstructor
@Getter
@ToString
public class BelongStation implements Serializable {
    /**
     * 编号
     */
    private String num;
    /**
     * 序号
     */
    @Setter
    private Short belong;
}
