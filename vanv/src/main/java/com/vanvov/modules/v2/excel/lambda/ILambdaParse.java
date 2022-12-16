package com.vanvov.modules.v2.excel.lambda;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/12
 */
@FunctionalInterface
public interface ILambdaParse {

    boolean execute(byte[] bytes);

}
