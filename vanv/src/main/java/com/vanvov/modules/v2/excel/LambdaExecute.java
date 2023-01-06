package com.vanvov.modules.v2.excel;

import com.vanvov.modules.v2.excel.lambda.ILambdaDownload;
import com.vanvov.modules.v2.excel.lambda.ILambdaParse;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/12
 */
public final class LambdaExecute {

    public static String download(ILambdaDownload download) {
        return download.execute();
    }

    public static boolean parse(ILambdaParse parse, byte[] bytes) {
        return parse.execute(bytes);
    }

}