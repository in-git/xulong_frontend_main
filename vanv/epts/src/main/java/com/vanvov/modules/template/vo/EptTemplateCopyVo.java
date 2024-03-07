package com.vanvov.modules.template.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/7
 */
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EptTemplateCopyVo {
    /**
     * 所属门店
     */
    private Long deptId;
    /**
     * 重命名
     */
    private String rename;
    /**
     * 拷贝列表
     */
    private List<Long> copyList;
}
