package com.vanvov.modules.common.aspectj;

import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 设置查询门店参数
 * @date 2022/12/22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Aspect
@Component
public class GenParamValueHandleAspect {
    private final TokenService tokenService;

    /**
     * 设置参数注解
     */
    @Pointcut("@annotation(com.vanvov.modules.common.annotation.GenParamValue)")
    public void point() {
    }

    @Before(value = "point()")
    public void doBefore(JoinPoint joinPoint) throws Throwable {
        // 注解
        GenParamValue annotation = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(GenParamValue.class);
        // 参数
        Object[] args = joinPoint.getArgs();
        // 判断是否有门店属性或是门店
        Field[] fields = args[0].getClass().getDeclaredFields();

        Field tField = null;
        if (annotation.pk()) {
            tField = Arrays.stream(fields).filter(t -> "id".equals(t.getName())).toArray(Field[]::new)[0];
        }
        if (tField == null && annotation.scope()) {
            tField = Arrays.stream(fields).filter(t -> "deptId".equals(t.getName())).toArray(Field[]::new)[0];
        }
        if (tField != null) {
            SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
            tField.setAccessible(true);
            tField.set(args[0], sysUser.getDeptId() == null ? -1L : sysUser.getDeptId());
        }
    }
}