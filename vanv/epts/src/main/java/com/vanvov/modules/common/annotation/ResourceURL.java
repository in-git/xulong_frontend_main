package com.vanvov.modules.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 锚定资源文件
 * @date 2023/6/20
 */
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ResourceURL {
    /**
     * 默认本机资源
     */
    String value() default "";
}
