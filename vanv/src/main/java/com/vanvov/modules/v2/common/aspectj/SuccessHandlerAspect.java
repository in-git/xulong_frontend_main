package com.vanvov.modules.v2.common.aspectj;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 返回结果包装
 */
@Slf4j
@Aspect
@Component
public class SuccessHandlerAspect {

    @Pointcut("execution(public Object com.vanvov.modules..controller.*.list(..)))")
    public void list() {

    }

    @Around(value = "list()")
    public Object doListAfter(ProceedingJoinPoint jp) throws Throwable {
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        //noinspection unchecked
        IPage<Object> object = (IPage<Object>) jp.proceed();
        success.put("msg", "查询成功");
        success.put("total", (int) object.getTotal());
        success.put("rows", object.getRecords());
        return success;
    }

    @Pointcut("execution(public Object com.vanvov.modules..controller.*.getInfo(..))||execution(public Object com.vanvov.modules..controller.*.add(..))||execution(public Object com.vanvov.modules..controller.*.edit(..))||execution(public Object com.vanvov.modules..controller.*.exist(..))||execution(public Object com.vanvov.modules..controller.*.news(..))")
    public void edit() {

    }

    @Around(value = "edit()")
    public Object doEditAfter(ProceedingJoinPoint jp) throws Throwable {
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("msg", "SUCCESS");
        success.put("data", jp.proceed());
        return success;
    }

    // fixme
    @Pointcut("execution(public Object com.vanvov.modules..controller.*.export(..))||execution(public Object com.vanvov.modules..controller.*.remove(..))||execution(public Object com.vanvov.modules..controller.*.cleanSendQueue(..))")
    public void remove() {
    }


    @Around(value = "remove()")
    public Object doRemoveAfter(ProceedingJoinPoint jp) throws Throwable {
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("msg", jp.proceed());
        return success;
    }
}
