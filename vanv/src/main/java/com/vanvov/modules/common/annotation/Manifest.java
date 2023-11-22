package com.vanvov.modules.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/22
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Manifest {
    int value() default 0;
}
