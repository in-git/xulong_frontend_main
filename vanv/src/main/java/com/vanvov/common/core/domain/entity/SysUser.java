package com.vanvov.common.core.domain.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户对象 sys_user
 *
 * @author vanv
 */
@NoArgsConstructor
@Data
@Accessors(chain = true)
@TableName("sys_user")
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "ID")
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    /**
     * 门店ID
     */
    @ExcelProperty(value = "门店ID")
    private Long deptId;

    /**
     * 用户账号
     */
    @NotBlank(message = "user account cannot be empty")
    @Size(max = 32, message = "The length of the user account cannot exceed 32 characters")
    @ExcelProperty(value = "手机号(账号)")
    private String userName;

    /**
     * 用户昵称
     */
    @Size(max = 20, message = "User nickname length cannot exceed 20 characters")
    @ExcelProperty(value = "姓名")
    private String nickName;

    /**
     * 用户邮箱
     */
    @Email(message = "Incorrect email format")
    @Size(max = 50, message = "The email length cannot exceed 50 characters")
    @ExcelProperty(value = "用户邮箱")
    private String email;

    /**
     * 手机号码
     */
    @Size(max = 11, message = "The length of the phone number cannot exceed 11 characters")
    @ExcelProperty(value = "手机号码")
    private String telephone;

    /**
     * 用户性别
     */
    @ExcelProperty(value = "用户性别")
    private String sex;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 语言
     */
    private String lang;

    /**
     * 密码
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /**
     * 帐号状态（0正常 1停用）
     */
    @ExcelProperty(value = "帐号状态")
    private String status;

    /**
     * 最后登录IP
     */
    @ExcelProperty(value = "最后登录IP")
    private String loginIp;

    /**
     * 最后登录时间
     */
    @ExcelProperty(value = "最后登录时间", converter = CustomDateConverter.class)
    private Date loginDate;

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
     * 角色对象
     */
    @TableField(exist = false)
    private Map<String, Object> params = new HashMap<>();

    /**
     * 角色对象
     */
    @TableField(exist = false)
    private List<SysRole> roles;

    /**
     * 角色组
     */
    @TableField(exist = false)
    private Long[] roleIds;


    public SysUser(Long userId) {
        this.userId = userId;
    }

    public boolean isAdmin() {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
    }

}
