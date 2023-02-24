package com.vanvov.modules.common.aspectj;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.common.annotation.SuccessHandle;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:42
 * @description: 包装响应结果(过渡使用)
 */
@Slf4j
@Aspect
@Component
public class ResultHandleAspect {

    // 配置切入点
    @Pointcut("@annotation(com.vanvov.modules.common.annotation.SuccessHandle)")
    public void point() {
    }

    private void executeEnd(long start) {
        // 执行结束
        log.info("查询总耗时: {} ms", (System.currentTimeMillis() - start));
        log.info("------------------------------------------------------");
    }

    @Around(value = "point()")
    public Object doAround(ProceedingJoinPoint jp) throws Throwable {
        log.info("=====================================================");
        // 开始执行
        long start = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();
        log.info("Remote：{} {} URL:{}   ", request.getRemoteAddr(), request.getMethod(), request.getRequestURL());
        log.info("响应方法：{}", jp.getSignature());
        log.debug("请求参数：{}", Arrays.toString(jp.getArgs()));

        Object proceed = jp.proceed();
        SuccessHandle annotation = ((MethodSignature) jp.getSignature()).getMethod().getAnnotation(SuccessHandle.class);

        Map<String, Object> resp = new HashMap<>();
        resp.put("code", HttpStatus.OK.value());
        // 数据放在消息体
        if (annotation.value() == 0) {
            resp.put("msg", "SUCCESS");
            resp.put("data", proceed);
            executeEnd(start);
            return resp;
        }
        // 已字符串形式返回
        if (annotation.value() == 1) {
            resp.put("msg", proceed);
            executeEnd(start);
            return resp;
        }
        // 解析分页查询结果
        if (proceed == null) {
            resp.put("msg", "没有查询到相关的数据");
            resp.put("total", 0);
            resp.put("rows", "[]");
            executeEnd(start);
            return resp;
        }
        //noinspection unchecked
        IPage<Object> object = (IPage<Object>) proceed;
        resp.put("msg", "查询成功");
        resp.put("total", (int) object.getTotal());
        resp.put("rows", object.getRecords());
        executeEnd(start);
        return resp;
    }
}
