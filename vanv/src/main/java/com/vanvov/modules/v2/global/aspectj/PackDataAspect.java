package com.vanvov.modules.v2.global.aspectj;

import com.vanvov.common.core.domain.AjaxResult;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 包装响应结果
 */
@Aspect
@Component
public class PackDataAspect {

    // 配置切入点
    @Pointcut("@annotation(com.vanvov.modules.v2.global.annotation.PackData)")
    public void point() {
    }

    @Around(value = "point()")
    public Object doAfter(ProceedingJoinPoint jp) throws Throwable {

        Object proceed = jp.proceed();

        if (proceed instanceof String) return AjaxResult.success((String) proceed, proceed);

        return AjaxResult.success("SUCCESS", proceed);
    }
}
