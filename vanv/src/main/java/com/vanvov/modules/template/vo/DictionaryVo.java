package com.vanvov.modules.template.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @description 字典映射实体
 * @author zsj
 * @date Sep 23, 2022 Fri 13:58
 * @remark 根据value取label，或者反之
 *  由于Template等模块
 */

@Data
public class DictionaryVo implements Serializable {
    private static final long serialVersionUID = 6114474984416116665L;

    private String dictValue;
    private String dictLabel;
}
