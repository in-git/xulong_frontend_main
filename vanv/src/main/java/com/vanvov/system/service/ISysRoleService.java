package com.vanvov.system.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.vo.SysRoleVo;

import java.util.function.Function;
import java.util.stream.Stream;

/**
 * 角色业务层
 *
 * @author vanv
 */
public interface ISysRoleService extends ICommonService<SysRole, SysRoleVo> {
    /**
     * 查询用户角色
     *
     * @param userId 用户ID
     */
    <T> T selectRolesByUserId(Long userId, Function<Stream<SysRole>, T> func);

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     */
    void insertRole(SysRoleVo role);

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     */
    void updateRole(SysRoleVo role);

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     */
    int deleteRoleByIds(Long[] roleIds);
}