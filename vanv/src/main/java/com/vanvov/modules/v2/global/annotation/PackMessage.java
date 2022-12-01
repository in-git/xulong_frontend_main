package com.vanvov.modules.v2.global.annotation;

import java.lang.annotation.*;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 20:33
 * @description: 包装返回消息
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PackMessage {
}
