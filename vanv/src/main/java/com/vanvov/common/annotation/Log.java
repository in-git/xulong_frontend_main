package com.vanvov.common.annotation;

import com.vanvov.common.enums.BusinessType;

import java.lang.annotation.*;

/**
 * 自定义操作日志记录注解
 *
 * @author vanv
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    /**
     * 模块
     */
    String title() default "";

    /**
     * 功能
     */
    BusinessType businessType() default BusinessType.OTHER;

    /**
     * 操作人类别
     * 0=其它,1=后台用户,2=手机端用户
     */
    int operatorType() default 1;

    /**
     * 是否保存请求的参数
     */
    boolean isSaveRequestData() default true;
}
