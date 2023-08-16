package com.vanvov.framework.web.service;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/8/16
 */
@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {
    private boolean permission(Collection<? extends GrantedAuthority> authorities, Object permission) {
        if (authorities == null || permission == null) return false;
        final Set<String> strings = Arrays.stream(((String) permission).split(",")).collect(Collectors.toSet());
        return authorities.stream().anyMatch(t -> strings.contains(t.getAuthority()));
    }

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return permission(authentication.getAuthorities(), permission);
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return permission(authentication.getAuthorities(), permission);
    }
}
