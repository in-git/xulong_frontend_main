package com.vanvov.modules.common.annotation;

import java.lang.annotation.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 根据角色类型填充门店ID
 * @date 2022/12/22
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface GenParamValue {
    /**
     * 所查询的数据是否有范围限制(门店限制)
     * true 则标识为门店表，填充至 id 字段
     */
    boolean scope() default false;

    /**
     * 用户列表中排除自己
     */
    boolean oneself() default false;

    /**
     * 查询本门店及一下所有子门店
     */
    boolean children() default false;
}
