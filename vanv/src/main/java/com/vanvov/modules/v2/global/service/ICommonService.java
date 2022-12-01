package com.vanvov.modules.v2.global.service;

import com.vanvov.modules.v2.param.RequestParams;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:49
 * @description: 通用接口
 */

public interface ICommonService<T extends RequestParams> {
    /**
     * @param param 查询条件
     * @return 查询结果
     */
    Object list(T param);

}
