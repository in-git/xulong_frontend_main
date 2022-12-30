package com.vanvov.modules.v2.common.aspectj;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/22
 */
@Aspect
@Component
public class GenPageValueAspect {
    // 配置切入点
    @Pointcut("@annotation(com.vanvov.modules.v2.common.annotation.GenPageValue)")
    public void point() {
    }

    @Before(value = "point()")
    public void doBefore(JoinPoint joinPoint) throws NoSuchFieldException, IllegalAccessException {
        Object[] args = joinPoint.getArgs();
        Class<?> tClass = args[0].getClass().getSuperclass();
        Field field = tClass.getDeclaredField("pageNum");
        field.setAccessible(true);
        Object o = field.get(args[0]);
        if (o == null) {
            field.set(args[0], 1);
        }
        field = tClass.getDeclaredField("pageSize");
        field.setAccessible(true);
        o = field.get(args[0]);
        if (o == null) {
            field.set(args[0], (int) Short.MAX_VALUE);
        }
    }
}