package com.vanvov.system.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.vo.SysUserVo;

/**
 * 用户 业务层
 *
 * @author vanv
 */
public interface ISysUserService extends ICommonService<SysUser, SysUserVo> {
    /**
     * 校验用户名称是否唯一
     *
     * @param vo 用户
     */
    void checkUserNameUnique(SysUserVo vo);

    /**
     * 校验号码/邮箱是否唯一
     *
     * @param vo 用户
     */
    void checkPhoneEmailUnique(SysUserVo vo);

    /**
     * 校验用户是否允许操作
     *
     * @param vo 用户
     */
    void checkUserAllowed(SysUserVo vo);

    /**
     * 新增用户
     *
     * @param vo 用户
     */
    SysUserVo insertUser(SysUserVo vo);

    /**
     * 修改用户
     *
     * @param vo 用户
     */
    SysUserVo updateUser(SysUserVo vo);

    /**
     * 批量删除用户
     *
     * @param userIds 需要删除的用户ID
     */
    int deleteUserByIds(Long[] userIds);
}