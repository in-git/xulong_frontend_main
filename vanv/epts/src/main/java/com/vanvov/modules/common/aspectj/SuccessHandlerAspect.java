package com.vanvov.modules.common.aspectj;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.http.IpUtils;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.manager.factory.AsyncFactory;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.system.domain.SysOperaLog;
import io.swagger.annotations.Api;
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
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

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
    @Pointcut("execution(public Object com.vanvov.modules..controller.*.list(..))||execution(public Object com.vanvov.modules..controller.*.market(..))||execution(public Object com.vanvov.modules..controller.*.groupsList(..))")
    public void list() {
    }

    /**
     * 新增/修改
     */
    @Pointcut("execution(public Object com.vanvov.modules..controller.*.add(..))||execution(public Object com.vanvov.modules..controller.*.edit(..))||execution(public Object com.vanvov.modules..controller.*.query(..))")
    public void edit() {
    }


    @Pointcut("execution(public Object com.vanvov.modules..controller.*.getInfo(..))||execution(public Object com.vanvov.modules..controller.*.exist(..))||execution(public Object com.vanvov.modules..controller.*.news(..))||execution(public Object com.vanvov.modules..controller.*.shift(..))||execution(public Object com.vanvov.modules..controller.*.recover(..))||execution(public Object com.vanvov.modules..controller.*.reject(..))||execution(public Object com.vanvov.modules..controller.*.through(..))")
    public void body() {
    }


    @Pointcut("execution(public Object com.vanvov.modules..controller.*.export(..))||execution(public Object com.vanvov.modules..controller.*.remove(..))||execution(public Object com.vanvov.modules..controller.*.cleanSendQueue(..))")
    public void msg() {
    }

    @Around(value = "list()")
    public Object doList(ProceedingJoinPoint jp) throws Throwable {
        log.info("=====================================================");
        // 开始执行
        long start = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();
        log.info("Remote：{} {} URL:{}", request.getRemoteAddr(), request.getMethod(), request.getRequestURL());
        log.info("Method：{} TimeZone: {}", jp.getSignature(), request.getHeader("Timezone"));
        log.debug("Params：{}", Arrays.toString(jp.getArgs()));
        // 解析分页查询结果
        Map<String, Object> map = new HashMap<>();
        map.put("code", HttpStatus.OK.value());
        IPage<Object> object;
        //noinspection unchecked
        object = (IPage<Object>) jp.proceed();
        map.put("msg", "SUCCESS");
        map.put("total", (int) object.getTotal());

        final String baseUrl = VanvConfig.getHttpPre();
        // 替换URL
        List<Object> records = object.getRecords();
        // 路径替换
        boolean URI = ((MethodSignature) jp.getSignature()).getMethod().isAnnotationPresent(ResourceURL.class);
        // 时区转换
        boolean timezone = ((MethodSignature) jp.getSignature()).getMethod().isAnnotationPresent(TimeZone.class);
        // 禁用编辑
        boolean disable = ((MethodSignature) jp.getSignature()).getMethod().isAnnotationPresent(Disable.class);
        if (!records.isEmpty() && (URI || timezone || disable)) {
            // 用户信息
            LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(request);
            Long deptId = loginUser.getUser().getDeptId();
            Field[] array = Arrays.stream(records.get(0).getClass().getDeclaredFields()).filter(t -> "deptId".equals(t.getName())).peek(t -> t.setAccessible(true)).toArray(Field[]::new);
            Field dField = array.length > 0 ? array[0] : null;

            Field[] fields = URI ? Arrays.stream(records.get(0).getClass().getDeclaredFields()).filter(t -> t.isAnnotationPresent(ResourceURL.class)).peek(t -> t.setAccessible(true)).toArray(Field[]::new) : new Field[0];
            Field[] timezones = timezone ? Arrays.stream(records.get(0).getClass().getDeclaredFields()).filter(t -> t.isAnnotationPresent(TimeZone.class)).peek(t -> t.setAccessible(true)).toArray(Field[]::new) : new Field[0];
            Field[] disables = disable ? Arrays.stream(records.get(0).getClass().getDeclaredFields()).filter(t -> t.isAnnotationPresent(Disable.class)).peek(t -> t.setAccessible(true)).toArray(Field[]::new) : new Field[0];

            // 时区
            String timeZone = request.getHeader("Timezone");
            ZoneId zoneId = Optional.ofNullable(timeZone).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());

            for (Object record : records) {
                for (Field field : fields) {
                    String string = (String) field.get(record);
                    if (string == null) continue;
                    if (string.isEmpty() || "#".equals(string)) {
                        field.set(record, null);
                    } else {
                        field.set(record, StrUtils.preUrlReplace(baseUrl, string));
                    }
                }

                for (Field field : timezones) {
                    if (null == field.get(record)) continue;
                    LocalDateTime dateTime = DateTimeUtils.dateToDateTime((Date) field.get(record));
                    LocalDateTime time = DateTimeUtils.browseTime(dateTime, zoneId);
                    field.set(record, DateTimeUtils.dateTimeToDate(time));
                }

                for (Field field : disables) {
                    if (null == field.get(record)) continue;
                    if (dField == null) continue;
                    field.set(record, !(deptId.equals(dField.get(record))));
                }
            }
        }

        map.put("rows", records);
        // 执行结束
        log.info("查询总耗时: {} ms", (System.currentTimeMillis() - start));
        log.info("------------------------------------------------------");
        return map;
    }

    /**
     * 记录日志
     *
     * @param args 参数
     * @param type 操作类型
     */
    private SysOperaLog structLog(ProceedingJoinPoint jp, String args, int type) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();
        SysOperaLog sLog = new SysOperaLog();
        // 读取类注解
        Api api = jp.getTarget().getClass().getAnnotation(Api.class);
        sLog.setTitle(Optional.ofNullable(api).map(Api::tags).filter(t -> t.length > 0).map(t -> t[0]).orElse("其他"));
        //TODO 新增或修改
        sLog.setBusinessType(type);
        // IP
        sLog.setIp(IpUtils.getIpAddr(request));
        // 操作人
        LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(request);
        sLog.setUserName(Optional.ofNullable(loginUser).map(LoginUser::getUsername).orElse(""));
        // 方法名
        sLog.setMethod(jp.getSignature().toString());
        // 请求方式
        sLog.setRequestMethod(request.getMethod());
        // 请求参数
        sLog.setOperaParam(args);
        //FIXME 默认WEB用户操作
        sLog.setOperatorType(1);
        // 默认状态
        sLog.setStatus(1);
        return sLog;
    }


    @Around(value = "edit()")
    public Object doEdit(ProceedingJoinPoint jp) throws Throwable {
        Object[] args = jp.getArgs();
        String name = jp.getSignature().getName();
        SysOperaLog structLog = structLog(jp, JSON.toJSONString(args), "edit".equals(name) ? 2 : 1);
        try {
            Map<String, Object> ajax = new HashMap<>();
            if (args == null || args.length == 0 || args[0] == null) {
                ajax.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
                ajax.put("msg", MessageUtils.message("request.param.empty"));
                return ajax;
            }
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
                            if (required != null && !required.isEmpty()) {
                                Object o = field.get(args[0]);
                                if (o == null || ((o instanceof String) && (((String) o).isEmpty()))) {
                                    throw new CustomI18nException(required);
                                }
                            }
                        } else {
                            // 属性不可添加，移除属性值
                            field.set(args[0], null);
                        }
                    } else if ("edit".equals(name)) {
                        // 属性可更新
                        if (value == 4 || value == 5 || value == 7) {
                            String required = field.getAnnotation(FieldExecuteAttr.class).required();
                            if (required != null && !required.isEmpty()) {
                                Object o = field.get(args[0]);
                                if (o == null || ((o instanceof String) && (((String) o).isEmpty()))) {
                                    throw new CustomI18nException(required);
                                }
                            }
                        } else {
                            field.set(args[0], null);
                        }
                    }
                }
                if (field.isAnnotationPresent(ResourceURL.class)) {
                    field.setAccessible(true);
                    String string = (String) field.get(args[0]);
                    if (string == null) continue;
                    if (string.isEmpty() || "#".equals(string)) {
                        field.set(args[0], null);
                    } else {
                        field.set(args[0], StrUtils.preUrlReplace("", string));
                    }
                }
            }
            ajax.put("code", HttpStatus.OK.value());
            ajax.put("msg", "SUCCESS");
            ajax.put("data", jp.proceed());

            structLog.setStatus(0);
            structLog.setDetails(JSON.toJSONString(ajax.get("data")));
            return ajax;
        } finally {
            AsyncFactory.recordOperaLog(structLog);
        }
    }


    @Around(value = "body()")
    public Object doBody(ProceedingJoinPoint jp) throws Throwable {
        Map<String, Object> success = new HashMap<>();
        success.put("code", HttpStatus.OK.value());
        success.put("msg", "SUCCESS");
        success.put("data", jp.proceed());
        return success;
    }


    @Around(value = "msg()")
    public Object doMsg(ProceedingJoinPoint jp) throws Throwable {
        SysOperaLog structLog = null;
        try {
            Map<String, Object> success = new HashMap<>();
            String name = jp.getSignature().getName();
            if ("remove".equals(name)) {
                structLog = structLog(jp, JSON.toJSONString(jp.getArgs()), 3);
            }
            Object proceed = jp.proceed();
            success.put("code", HttpStatus.OK.value());
            success.put("msg", proceed);

            if (structLog != null) structLog.setStatus(0);
            return success;
        } finally {
            AsyncFactory.recordOperaLog(structLog);
        }
    }
}