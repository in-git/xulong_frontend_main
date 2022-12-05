package com.vanvov.modules.v2.common.aspectj;

import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.modules.v2.common.annotation.PackMessage;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 成功数据回传包装
 */
@Aspect
@Component
public class SuccessAspect {

    @Pointcut("execution(public Object com.vanvov.modules.v2..controller..*(..)))")
    public void data() {
    }

    @Around(value = "data()")
    public Object doAfter(ProceedingJoinPoint jp) throws Throwable {

        Object proceed = jp.proceed();

        MethodSignature signature = (MethodSignature) jp.getSignature();
        if (signature.getMethod().getAnnotation(PackMessage.class) == null) {
            // 返回结果
            return AjaxResult.success("SUCCESS", proceed);
        }
        // 返回消息
        return AjaxResult.success((String) proceed);
    }
}
