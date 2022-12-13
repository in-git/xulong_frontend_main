package com.vanvov.modules.v2.common.annotation;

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
     * 0 返回为结果 1 返回为消息 2 解析分页查询后返回结果
     *
     * @return 默认为结果
     */
    int value() default 0;
}
