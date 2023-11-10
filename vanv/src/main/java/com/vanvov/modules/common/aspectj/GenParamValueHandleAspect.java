package com.vanvov.modules.common.aspectj;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.store.service.IEptStoreService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 设置查询门店参数
 * @date 2022/12/22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Aspect
@Component
public class GenParamValueHandleAspect {
    private final TokenService tokenService;

    private final IEptStoreService iEptStoreService;

    /**
     * 设置参数注解
     */
    @Pointcut("@annotation(com.vanvov.modules.common.annotation.GenParamValue)")
    public void point() {
    }

    @Before(value = "point()")
    public void doBefore(JoinPoint joinPoint) throws Throwable {
        // 注解
        GenParamValue annotation = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(GenParamValue.class);
        // 参数
        Object[] args = joinPoint.getArgs();
        // 判断是否有门店属性或是门店
        Field[] fields = args[0].getClass().getDeclaredFields();
        // 字段名
        final String name = annotation.scope() ? "id" : "deptId";

        for (Field tField : fields) {
            if (annotation.oneself() && tField.getName().equals("userId")) {
                LoginUser user = tokenService.getLoginUser(ServletUtils.getRequest());
                tField.setAccessible(true);
                tField.set(args[0], user.getUser().getUserId());
            } else if (name.equals(tField.getName())) {
                LoginUser user = tokenService.getLoginUser(ServletUtils.getRequest());
                tField.setAccessible(true);

                Long deptId = user.getUser().getDeptId();
                deptId = user.hasAnyRole("admin", "common", "manager") ? 0L : (deptId == null ? -1L : deptId);
                tField.set(args[0], deptId);

                if (annotation.children()) {
                    Field[] declaredFields = args[0].getClass().getSuperclass().getDeclaredFields();
                    Field field = Arrays.stream(declaredFields).filter(t -> t.getName().equals("scope")).findFirst().orElse(null);

                    if (field == null) return;
                    field.setAccessible(true);
                    // 查询所有标识
                    if (!"3".equals(field.get(args[0]))) return;

                    // 查询所有子级门店
                    Long[] values = iEptStoreService.parents(user).values().toArray(Long[]::new);
                    if (values.length == 0) return;

                    Field params = Arrays.stream(declaredFields).filter(t -> t.getName().equals("params")).findFirst().orElse(null);
                    if (params == null) return;
                    params.setAccessible(true);

                    @SuppressWarnings("unchecked")
                    Map<String, Object> object = (Map<String, Object>) params.get(args[0]);
                    object.put("children", values);
                    params.set(args[0], object);
                }
                return;
            }
        }
    }
}