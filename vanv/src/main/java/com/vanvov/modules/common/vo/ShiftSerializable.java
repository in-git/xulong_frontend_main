package com.vanvov.modules.common.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/7
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class ShiftSerializable {
    @NotNull(message = "sunlux.dept.to.empty")
    private Long to;

    private Long[] list;
}