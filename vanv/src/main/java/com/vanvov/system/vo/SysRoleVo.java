package com.vanvov.system.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/8/10
 * @description:
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("角色视图对象")
public class SysRoleVo extends PramsVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 角色ID
     */
    @TableId(value = "role_id", type = IdType.AUTO)
    private Long roleId;

    /**
     * 角色名称
     */
    @NotBlank(message = "role.name.invalid")
    @Size(max = 30, message = "role.name.max.size")
    private String roleName;

    /**
     * 角色权限
     */
    @NotBlank(message = "role.key.invalid")
    @Size(max = 100, message = "role.key.max.size")
    private String roleKey;

    /**
     * 角色排序
     */
    private Integer roleSort;

    /**
     * 数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限）
     */
    private String dataScope;

    /**
     * 菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示）
     */
    private boolean menuCheckStrictly;

    /**
     * 角色状态（0正常 1停用）
     */
    private String status;

    /**
     * 角色归属
     */
    private Long deptId;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者
     */
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 菜单
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ExcelIgnore
    private Long[] menuIds;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean disable;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean i18n;

    /**
     * 翻译
     */
    public boolean isI18n() {
        return roleId != null && roleId < 100;
    }

    public boolean isAdmin() {
        return roleId != null && 1L == roleId;
    }

    public static boolean isAdmin(Long roleId) {
        return roleId != null && 1L == roleId;
    }
}