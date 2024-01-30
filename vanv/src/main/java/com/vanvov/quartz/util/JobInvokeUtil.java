package com.vanvov.quartz.util;

import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.quartz.domain.SysJob;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * 任务执行工具
 *
 * @author vanv
 */
public class JobInvokeUtil {
    private static final Logger logger = LoggerFactory.getLogger("quartz-jobs");

    /**
     * 执行方法
     *
     * @param sysJob 系统任务
     */
    public static void invokeMethod(SysJob sysJob) throws Exception {
        String invokeTarget = sysJob.getInvokeTarget();
        String[] strings;
        if (!invokeTarget.contains("(")) {
            strings = invokeTarget.split("\\.");
        } else {
            strings = invokeTarget.substring(0, invokeTarget.indexOf("(")).split("\\.");
        }
        if (strings.length < 2) {
            logger.error("Job invoke 无效.{}", invokeTarget);
            return;
        }
        Object bean;
        try {
            if (strings.length == 2) {
                bean = SpringUtils.getBean(strings[0]);
            } else {
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i < strings.length - 1; i++) {
                    builder.append(strings[i]).append(".");
                }
                bean = Class.forName(builder.substring(0, builder.length() - 1)).getDeclaredConstructor().newInstance();
            }
        } catch (BeansException | InstantiationException | IllegalAccessException | IllegalArgumentException |
                 InvocationTargetException | NoSuchMethodException | SecurityException | ClassNotFoundException e) {
            logger.error("Job invoke: {}", invokeTarget, e);
            return;
        }

        String methodName = strings[strings.length - 1];
        List<Object[]> methodParams = getMethodParams(invokeTarget);
        if (Objects.nonNull(methodName)) {
            if (Objects.nonNull(methodParams) && !methodParams.isEmpty()) {
                Method method = bean.getClass().getDeclaredMethod(methodName, getMethodParamsType(methodParams));
                Object[] args = getMethodParamsValue(methodParams);
                method.invoke(bean, args);
            } else {
                Method method = bean.getClass().getDeclaredMethod(methodName);
                method.invoke(bean);
            }
        }
        logger.debug("Job invoke: {} {} {}", invokeTarget, bean.getClass().getSimpleName(), methodName);
    }

    /**
     * 获取method方法参数相关列表
     *
     * @param invokeTarget 目标字符串
     * @return method方法相关参数列表
     */
    public static List<Object[]> getMethodParams(String invokeTarget) {
        String methodStr = StringUtils.substringBetween(invokeTarget, "(", ")");
        if (StringUtils.isEmpty(methodStr)) {
            return null;
        }
        String[] methodParams = methodStr.split(",");
        List<Object[]> classs = new LinkedList<>();
        for (String methodParam : methodParams) {
            String str = StringUtils.trimToEmpty(methodParam);
            // String字符串类型，包含'
            if (StringUtils.contains(str, "'")) {
                classs.add(new Object[]{StringUtils.replace(str, "'", ""), String.class});
            }
            // boolean布尔类型，等于true或者false
            else if (StringUtils.equals(str, "true") || StringUtils.equalsIgnoreCase(str, "false")) {
                classs.add(new Object[]{Boolean.valueOf(str), Boolean.class});
            }
            // long长整形，包含L
            else if (StringUtils.containsIgnoreCase(str, "L")) {
                classs.add(new Object[]{Long.valueOf(StringUtils.replaceIgnoreCase(str, "L", "")), Long.class});
            }
            // double浮点类型，包含D
            else if (StringUtils.containsIgnoreCase(str, "D")) {
                classs.add(new Object[]{Double.valueOf(StringUtils.replaceIgnoreCase(str, "D", "")), Double.class});
            }
            // 其他类型归类为整形
            else {
                classs.add(new Object[]{Integer.valueOf(str), Integer.class});
            }
        }
        return classs;
    }

    /**
     * 获取参数类型
     *
     * @param methodParams 参数相关列表
     * @return 参数类型列表
     */
    public static Class<?>[] getMethodParamsType(List<Object[]> methodParams) {
        Class<?>[] classs = new Class<?>[methodParams.size()];
        int index = 0;
        for (Object[] os : methodParams) {
            classs[index] = (Class<?>) os[1];
            index++;
        }
        return classs;
    }

    /**
     * 获取参数值
     *
     * @param methodParams 参数相关列表
     * @return 参数值列表
     */
    public static Object[] getMethodParamsValue(List<Object[]> methodParams) {
        Object[] classs = new Object[methodParams.size()];
        int index = 0;
        for (Object[] os : methodParams) {
            classs[index] = os[0];
            index++;
        }
        return classs;
    }
}
