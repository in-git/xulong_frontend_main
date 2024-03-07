package com.vanvov.common.core.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vanvov.system.domain.SysUser;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 登录用户身份权限
 *
 * @author vanv
 */

@Data
@NoArgsConstructor
@Accessors(chain = true)
public class LoginUser implements UserDetails {
    private static final long serialVersionUID = 1L;
    /**
     * 用户唯一标识
     */
    private String token;
    /**
     * 登录时间
     */
    private Long loginTime;
    /**
     * 过期时间
     */
    private Long expireTime;
    /**
     * 登录IP地址
     */
    private String ipaddr;
    /**
     * 登录地点
     */
    private String loginLocation;
    /**
     * 浏览器类型
     */
    private String browser;
    /**
     * 操作系统
     */
    private String os;
    /**
     * 用户信息
     */
    private SysUser user;
    /**
     * 角色列表
     */
    private Set<String> roles;
    /**
     * 权限列表
     */
    private Set<String> permissions;

    public LoginUser(SysUser user, Set<String> roles, Set<String> permissions) {
        this.user = user;
        this.roles = roles == null ? new HashSet<>() : roles;
        this.permissions = permissions == null ? new HashSet<>() : permissions;
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }

    /**
     * 账户是否未过期,过期无法验证
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 指定用户是否解锁,锁定的用户无法进行身份验证
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 指示是否已过期的用户的凭据(密码),过期的凭据防止认证
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 是否可用 ,禁用的用户不能身份验证
     */
    @Override
    public boolean isEnabled() {
        return true;
    }

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 角色
        Stream<SimpleGrantedAuthority> roles = getRoles().stream().map(t -> new SimpleGrantedAuthority("ROLE_" + t));
        // 权限
        Stream<SimpleGrantedAuthority> permissions = getPermissions().stream().map(SimpleGrantedAuthority::new);

        return Stream.concat(roles, permissions).collect(Collectors.toSet());
    }

    /**
     * 包含任意角色
     *
     * @param roles 角色
     */
    public boolean hasAnyRole(String... roles) {
        if (roles == null || roles.length == 0) return false;
        if (roles.length == 1) {
            return getRoles().contains(roles[0]);
        }
        final Set<String> strings = Arrays.stream(roles).collect(Collectors.toSet());
        return getRoles().stream().anyMatch(strings::contains);
    }
}