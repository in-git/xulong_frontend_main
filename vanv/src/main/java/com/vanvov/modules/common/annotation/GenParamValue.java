package com.vanvov.modules.common.annotation;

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
     * 所查询的数据是否有范围限制(门店限制)
     */
    boolean scope() default false;

    /**
     * 门店主键
     */
    boolean pk() default false;
}
