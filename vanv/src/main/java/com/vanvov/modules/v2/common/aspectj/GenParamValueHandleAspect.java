package com.vanvov.modules.v2.common.aspectj;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.core.domain.entity.SysRole;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.v2.common.annotation.GenParamValue;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/22
 */
@RequiredArgsConstructor
@Aspect
@Component
public class GenParamValueHandleAspect {

    private final TokenService tokenService;

    private final IEptStoreService eptStoreService;

    // 配置切入点
    @Pointcut("@annotation(com.vanvov.modules.v2.common.annotation.GenParamValue)")
    public void point() {
    }

    @Before(value = "point()")
    public void doBefore(JoinPoint joinPoint) throws Throwable {
        // 注解
        GenParamValue setting = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(GenParamValue.class);

        Object[] args = joinPoint.getArgs();
        // 判断是否有门店属性
        Field[] fields = Arrays.stream(args[0].getClass().getDeclaredFields()).filter(t -> "deptId".equals(t.getName())).toArray(Field[]::new);
        // 设置默认页码
        for (Field field : args[0].getClass().getSuperclass().getDeclaredFields()) {

            Object o;
            if ("pageNum".equals(field.getName())) {
                field.setAccessible(true);
                o = field.get(args[0]);
                if (o == null) {
                    field.set(args[0], setting.current());
                }
                continue;
            }

            if ("pageSize".equals(field.getName())) {
                field.setAccessible(true);
                o = field.get(args[0]);
                if (o == null) {
                    field.set(args[0], setting.size());
                }
                continue;
            }

            // 需要按门店隔离查询
            if (fields.length > 0 && "deptIds".equals(field.getName())) {
                SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
                // 设置门店参数
                fields[0].setAccessible(true);
                fields[0].set(args[0], sysUser.getDeptId());
                // 判断账号的角色
                List<SysRole> roles = sysUser.getRoles();
                // 超级管理员，查询全部
                if (roles.stream().anyMatch(t -> "admin".equals(t.getRoleKey()))) {
                    continue;
                }

                field.setAccessible(true);
                // 查询总店以及总店下的分店数据
                if (roles.stream().anyMatch(t -> "major".equals(t.getRoleKey()))) {
                    LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
                    wrapper.select(EptStore::getId).eq(EptStore::getId, sysUser.getDeptId()).or().eq(EptStore::getParentId, sysUser.getDeptId());
                    Long[] set = eptStoreService.list(wrapper).stream().map(EptStore::getId).distinct().toArray(Long[]::new);
                    field.set(args[0], set);
                    continue;
                }
                // 未知角色,设置不可查询
                Long value = 0L;
                // 查询分店
                if (roles.stream().anyMatch(t -> "branch".equals(t.getRoleKey()))) {
                    value = sysUser.getDeptId();
                }
                field.set(args[0], new Long[]{value});
            }
        }

    }

}