package com.vanvov.modules.v2.common.annotation;

import java.lang.annotation.*;

/**
 * @author: HuangYongLang
 * @Date: 2022/12/20
 * @Description: 数据字段的注解，根据值来判断增删改数据的填充情况
 * @Version: 1.0
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FieldExecuteAttr {
    /**
     * @return 1查询 2新增 4修改 1 + 2 = 3 | 1 + 4 = 5 | 1 + 2 + 4 = 7 全部权限
     */
    int value() default 7;

    String required() default "";
}
