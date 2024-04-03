package com.vanvov.system.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vanvov.modules.common.utils.StrUtils;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 路由配置信息
 *
 * @author vanv
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVo {
    /**
     * 菜单ID
     */
    private Long id;
    /**
     * 路由名字
     */
    private String name;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 是否隐藏路由，当设置 true 的时候该路由不会再侧边栏出现
     */
    private boolean hidden;

    /**
     * 重定向地址，当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
     */
    private String redirect;

    /**
     * 组件地址
     */
    private String component;

    /**
     * 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
     */
    private Boolean alwaysShow;

    /**
     * 其他元素
     */
    private MetaVo meta;

    /**
     * 子路由
     */
    private List<RouterVo> children;

    public RouterVo(SysMenuVo node) {
        this.id = node.getMenuId();
        this.hidden = "1".equals(node.getVisible());
        this.name = getRouteName(node);
        this.path = getRouterPath(node);
        this.component = getRouterComponent(node);
        MetaVo tMeta = new MetaVo(node.getMenuName(), node.getIcon(), 1 == node.getIsCache(), 0 == node.getIsFrame() ? node.getPath() : null);
        if (isMenuFrame(node)) {
            List<RouterVo> childrenList = new ArrayList<>();
            RouterVo children = new RouterVo();
            children.setName(StrUtils.upperFirst(node.getPath()));
            children.setPath(node.getPath());
            children.setComponent(node.getComponent());
            children.setMeta(tMeta);
            childrenList.add(children);
            this.children = childrenList;
        } else {
            this.meta = tMeta;
        }
    }

    /**
     * 菜单内部跳转
     *
     * @param node 菜单
     */
    public final boolean isMenuFrame(SysMenuVo node) {
        return 0 == node.getParentId().intValue() && "C".equals(node.getMenuType()) && 1 == node.getIsFrame();
    }

    /**
     * parent_view组件
     *
     * @param node 菜单
     */
    public final boolean isParentView(SysMenuVo node) {
        return 0 != node.getParentId().intValue() && "M".equals(node.getMenuType());
    }

    /**
     * 获取路由名称
     *
     * @param node 菜单
     */
    public final String getRouteName(SysMenuVo node) {
        // 非外链并且是一级目录（类型为目录）
        return isMenuFrame(node) ? "" : StrUtils.upperFirst(node.getPath());
    }

    /**
     * 获取路由地址
     *
     * @param node 菜单
     */
    public final String getRouterPath(SysMenuVo node) {
        String nodePath = node.getPath();
        // 非外链并且是一级目录（类型为目录）
        if (0 == node.getParentId().intValue() && "M".equals(node.getMenuType()) && 1 == node.getIsFrame()) {
            nodePath = "/" + node.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(node)) {
            nodePath = "/";
        }
        return nodePath;
    }

    /**
     * 获取组件信息
     *
     * @param node 菜单
     */
    public final String getRouterComponent(SysMenuVo node) {
        if (StringUtils.isBlank(node.getComponent()) && isParentView(node)) return "ParentView";
        if (StringUtils.isNotBlank(node.getComponent()) && !isMenuFrame(node)) return node.getComponent();
        return "Layout";
    }
}