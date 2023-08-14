package com.vanvov.system.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * TreeSelect树结构实体类
 *
 * @author vanv
 */

@Data
@NoArgsConstructor
@Accessors(chain = true)
public class TreeSelect implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 节点ID
     */
    private Long id;
    /**
     * 节点名称
     */
    private String label;
    /**
     * 子节点
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<TreeSelect> children;

    public TreeSelect(SysMenuVo vo) {
        this.id = vo.getMenuId();
        this.label = vo.getMenuName();
    }
}