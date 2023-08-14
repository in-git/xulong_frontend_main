package com.vanvov.framework.web.service;

import cn.hutool.core.lang.Validator;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.UserStatus;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Set;

/**
 * 用户验证处理
 *
 * @author vanv
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final VanvConfig vanvConfig;
    private final RedisCache redisCache;
    private final ISysUserService userService;
    private final SysPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userService.lambdaQuery().eq(SysUser::getUserName, username).one();
        if (Validator.isNull(user)) {
            log.info("登录用户：{} 不存在.", username);
            throw new UsernameNotFoundException(MessageUtils.message("user.login.not.exists", username));
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new CustomI18nException("user.password.active");
        }
        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUser user) {
        // 处理单点登录
        if (vanvConfig.isSso()) {
            // 已登录用户列表
            Collection<String> keys = redisCache.keys(RedisKey.LOGIN_TOKEN_KEY + "*");
            final String userName = user.getUserName();
            for (String key : keys) {
                LoginUser t = redisCache.getCacheObject(key);
                if (t == null) continue;
                // 踢出其他登录
                if (userName.equals(t.getUsername())) {
                    redisCache.deleteObject(key);
                }
            }
        }
        // 角色
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限
        Set<String> permissions = permissionService.getMenuPermission(user);

        return new LoginUser(user, roles, permissions);
    }
}
