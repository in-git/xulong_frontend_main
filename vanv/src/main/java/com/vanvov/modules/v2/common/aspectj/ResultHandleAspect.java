package com.vanvov.modules.v2.common.aspectj;

import com.baomidou.mybatisplus.core.metadata.IPage;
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
 * @description: 包装响应结果(过渡使用)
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

        Map<String, Object> resp = new HashMap<>();
        resp.put("code", 200);
        // 数据放在消息体
        if (annotation.value() == 0) {
            resp.put("msg", "SUCCESS");
            resp.put("data", proceed);
            return resp;
        }
        // 已字符串形式返回
        if (annotation.value() == 1) {
            resp.put("msg", proceed);
            return resp;
        }
        // 解析分页查询结果
        if (proceed == null) {
            resp.put("msg", "没有查询到相关的数据");
            resp.put("total", 0);
            resp.put("rows", "[]");
            return resp;
        }
        //noinspection unchecked
        IPage<Object> object = (IPage<Object>) proceed;
        resp.put("msg", "查询成功");
        resp.put("total", (int) object.getTotal());
        resp.put("rows", object.getRecords());
        return resp;
    }
}
