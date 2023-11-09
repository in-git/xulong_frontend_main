package com.vanvov.modules.store.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/9
 */
@NoArgsConstructor
@Getter
@ToString
public class EptStoreParents {
    /**
     * 门店ID
     */
    private Long id;
    /**
     * 编号
     */
    private String no;

    public EptStoreParents(Long id, String no) {
        this.id = id;
        this.no = no;
    }
}
