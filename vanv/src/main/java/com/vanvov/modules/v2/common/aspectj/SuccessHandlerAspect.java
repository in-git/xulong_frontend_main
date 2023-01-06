package com.vanvov.modules.v2.common.aspectj;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.v2.common.annotation.FieldExecuteAttr;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 返回结果包装
 */
@Slf4j
@Aspect
@Component
public class SuccessHandlerAspect {
    /**
     * 查询
     */
    @Pointcut("execution(public Object com.vanvov.modules..controller.*.list(..))")
    public void list() {
    }

    /**
     * 新增/修嘎
     */
    @Pointcut("execution(public Object com.vanvov.modules..controller.*.add(..))||execution(public Object com.vanvov.modules..controller.*.edit(..))")
    public void edit() {
    }


    @Pointcut("execution(public Object com.vanvov.modules..controller.*.getInfo(..))||execution(public Object com.vanvov.modules..controller.*.exist(..))||execution(public Object com.vanvov.modules..controller.*.news(..))")
    public void body() {
    }


    @Pointcut("execution(public Object com.vanvov.modules..controller.*.export(..))||execution(public Object com.vanvov.modules..controller.*.remove(..))||execution(public Object com.vanvov.modules..controller.*.cleanSendQueue(..))")
    public void msg() {
    }

    @Around(value = "list()")
    public Object doList(ProceedingJoinPoint jp) throws Throwable {
        log.debug("=====================================================");
        // 开始时间
        long start = System.currentTimeMillis();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();

        log.debug("请求来源：" + request.getRemoteAddr());
        log.debug("请求URL：" + request.getRequestURL().toString());
        log.debug("请求方式：" + request.getMethod());
        log.debug("响应方法：" + jp.getSignature().getDeclaringTypeName() + "." + jp.getSignature().getName());
        log.debug("请求参数：" + Arrays.toString(jp.getArgs()));
        log.debug("连接点的方法签名对象：" + jp.getSignature());

        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        //noinspection unchecked
        IPage<Object> object = (IPage<Object>) jp.proceed();
        success.put("msg", "查询成功");
        success.put("total", (int) object.getTotal());
        success.put("rows", object.getRecords());

        // 执行结束时间
        log.debug("查询总耗时: {} ms", (System.currentTimeMillis() - start));
        log.debug("------------------------------------------------------");
        return success;
    }


    @Around(value = "edit()")
    public Object doEdit(ProceedingJoinPoint jp) throws Throwable {
        Object[] args = jp.getArgs();
        if (args == null || args.length == 0 || args[0] == null) {
            throw new CustomException("请求参数不能为空");
        }
        String name = jp.getSignature().getName();
        Class<?> tClass = args[0].getClass();
        // 所有属性
        for (Field field : tClass.getDeclaredFields()) {
            // 判断属性是否包含注解
            if (field.isAnnotationPresent(FieldExecuteAttr.class)) {
                int value = field.getAnnotation(FieldExecuteAttr.class).value();
                field.setAccessible(true);
                if ("add".equals(name)) {
                    // 属性可添加
                    if (value == 2 || value == 3 || value == 7) {
                        // 属性为必填
                        String required = field.getAnnotation(FieldExecuteAttr.class).required();
                        if (required != null && required.length() > 0) {
                            Object o = field.get(args[0]);
                            if (o == null || ((o instanceof String) && (((String) o).length() == 0))) {
                                throw new CustomException(required);
                            }
                        }
                    } else {
                        // 属性不可添加，移除属性值
                        field.set(args[0], null);
                    }
                } else {
                    // 属性可更新
                    if (value == 4 || value == 5 || value == 7) {
                        String required = field.getAnnotation(FieldExecuteAttr.class).required();
                        if (required != null && required.length() > 0) {
                            Object o = field.get(args[0]);
                            if (o == null || ((o instanceof String) && (((String) o).length() == 0))) {
                                throw new CustomException(required);
                            }
                        }
                    } else {
                        field.set(args[0], null);
                    }
                }
            }
        }
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("msg", "SUCCESS");
        success.put("data", jp.proceed());
        return success;
    }


    @Around(value = "body()")
    public Object doBody(ProceedingJoinPoint jp) throws Throwable {
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("msg", "SUCCESS");
        success.put("data", jp.proceed());
        return success;
    }


    @Around(value = "msg()")
    public Object doMsg(ProceedingJoinPoint jp) throws Throwable {
        // 解析分页查询结果
        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("msg", jp.proceed());
        return success;
    }
}
