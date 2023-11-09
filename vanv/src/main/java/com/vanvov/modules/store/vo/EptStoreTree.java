package com.vanvov.modules.store.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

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
public class EptStoreTree {
    private Long id;
    private String name;
    private String num;
    private List<EptStoreTree> children;
}
