package com.vanvov.modules.v2.common.service;

import com.vanvov.modules.v2.common.param.RequestParams;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:49
 * @description: 通用接口
 */

public interface ICommonService {
    /**
     * @param param  查询条件
     * @param params 额外参数
     * @return 查询结果
     */
    Object list(RequestParams param, String... params);


}
