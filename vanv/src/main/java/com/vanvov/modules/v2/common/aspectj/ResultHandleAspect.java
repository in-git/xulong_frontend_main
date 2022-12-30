package com.vanvov.modules.v2.common.aspectj;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 包装响应结果
 */
@Aspect
@Component
public class ResultHandleAspect {

    // 配置切入点
    @Pointcut("@annotation(com.vanvov.modules.v2.common.annotation.SuccessHandle)")
    public void point() {
    }

    @Around(value = "point()")
    public Object doAround(ProceedingJoinPoint jp) throws Throwable {

        Object proceed = jp.proceed();
        SuccessHandle annotation = ((MethodSignature) jp.getSignature()).getMethod().getAnnotation(SuccessHandle.class);
        // 数据放在消息体
        if (annotation.value() == 0) {
            return AjaxResult.success("SUCCESS", proceed);
        }
        // 已字符串形式返回
        if (annotation.value() == 1) {
            return AjaxResult.success((String) proceed);
        }
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        if (proceed == null) {
            success.put("msg", "没有查询到相关的数据");
            success.put("total", 0);
            success.put("rows", "[]");
            return success;
        }
        //noinspection unchecked
        IPage<Object> object = (IPage<Object>) proceed;
        success.put("msg", "查询成功");
        success.put("total", (int) object.getTotal());
        success.put("rows", object.getRecords());
        return success;
    }
}
