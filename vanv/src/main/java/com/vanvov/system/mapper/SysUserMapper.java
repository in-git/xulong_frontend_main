package com.vanvov.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.core.domain.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表 数据层
 *
 * @author vanv
 */
public interface SysUserMapper extends BaseMapper<SysUser> {
    IPage<SysUser> selectUserList(IPage<SysUser> page, @Param("ew") SysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    SysUser selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    SysUser selectUserById(Long userId);
}