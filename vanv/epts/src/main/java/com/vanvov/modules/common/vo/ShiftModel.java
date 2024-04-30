package com.vanvov.modules.common.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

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
public class ShiftModel<T extends Serializable> {
    @NotNull(message = "sunlux.dept.to.empty")
    private Long to;

    private T[] list;
}