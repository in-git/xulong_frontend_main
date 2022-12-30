package com.vanvov.modules.v2.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 用于设置默认页码与默认行数，主要是生成list项是使用
 * @date 2022/12/22
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface GenPageValue {

}
