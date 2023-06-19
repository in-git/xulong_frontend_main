package com.vanvov.modules.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 国际化注解
 * @date 2023/6/19
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface I18n {
    String value() default "";
}
