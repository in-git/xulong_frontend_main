package com.vanvov.modules.v2.common.aspectj;

import com.vanvov.common.utils.MessageUtils;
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
 * @description: 全局异常返回结果转Ajax.
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlerAspect {

    @Pointcut("execution(public Object com.vanvov.framework.web.exception.GlobalExceptionHandler.handler(..)))")
    public void data() {
    }

    @Around(value = "data()")
    public Object doAround(ProceedingJoinPoint jp) {

        Map<String, Object> map = new HashMap<>();
        map.put("code", 500);
        Object proceed;
        try {
            proceed = jp.proceed();
        } catch (Throwable throwable) {
            log.error("ExceptionHandler: ", throwable);
            map.put("msg", MessageUtils.message("sys.unknown.error"));
            return map;
        }
        map.put("msg", proceed.toString());
        // 返回消息
        return map;
    }
}
