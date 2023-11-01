package com.vanvov.modules.common.annotation;

import java.lang.annotation.*;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:33
 * @description: 包装返回结果
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SuccessHandle {
    /**
     * true 返回为结果 false 返回为消息
     *
     * @return 默认为结果
     */
    boolean value() default true;
}
