package com.vanvov.modules.common.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/8
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class DomainShift {
    /**
     * 标签ID
     */
    private String tagCode;
    /**
     * 门店编号
     */
    private String storeNo;
}
