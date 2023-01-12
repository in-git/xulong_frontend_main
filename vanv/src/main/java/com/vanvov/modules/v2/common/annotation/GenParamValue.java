package com.vanvov.modules.v2.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 设置默认的参数
 * @date 2022/12/22
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface GenParamValue {
    /**
     * 默认第一页
     */
    int current() default 1;

    /**
     * 默认10条数据
     */
    int size() default 10;

    /**
     * 所查询的数据是否有范围限制(门店限制)
     */
    boolean scope() default false;

    /**
     * 门店主键
     */
    boolean pk() default false;
}
