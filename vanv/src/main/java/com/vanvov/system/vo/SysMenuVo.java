package com.vanvov.system.vo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/8/10
 * @description:
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("菜单视图对象")
public class SysMenuVo extends PramsVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 菜单ID
     */
    @TableId(value = "menu_id", type = IdType.AUTO)
    private Long menuId;

    /**
     * 菜单名称
     */
    @NotBlank(message = "Menu name cannot be empty")
    @Size(max = 50, message = "The menu name cannot exceed 50 characters in length")
    private String menuName;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 路由地址
     */
    @Size(max = 200, message = "The routing address cannot exceed 200 characters")
    private String path;

    /**
     * 组件路径
     */
    @Size(max = 200, message = "The component path cannot exceed 255 characters")
    private String component;

    /**
     * 是否为外链（0是 1否）
     */
    private Short isFrame;

    /**
     * 是否缓存（0缓存 1不缓存）
     */
    private Short isCache;

    /**
     * 类型（M目录 C菜单 F按钮）
     */
    @NotBlank(message = "Menu type cannot be empty")
    private String menuType;

    /**
     * 显示状态（0显示 1隐藏）
     */
    private String visible;

    /**
     * 菜单状态（0显示 1隐藏）
     */
    private String status;

    /**
     * 权限字符串
     */
    @Size(max = 100, message = "The length of the permission identifier cannot exceed 100 characters")
    private String perms;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 指定菜单列表内
     */
    @JsonIgnore
    private Long[] menuIds;

    /**
     * 指定菜单类型
     */
    @JsonIgnore
    private String[] menuTypes;

    /**
     * 子菜单
     */
    private List<SysMenuVo> children = new ArrayList<>();
}