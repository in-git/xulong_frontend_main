package com.vanvov.modules.priceTag.service;

import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.v2.common.service.ICommonService;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层接口
 * @date 2022-12-25
 */
public interface IEptPriceTagService extends ICommonService<EptPriceTag, EptPriceTagVo> {
    /**
     * 绑定与下发
     *
     * @param vo 操作的价签
     */
    void bindPush(EptPriceTagVo vo);

    /**
     * 批量绑定价签
     *
     * @param bytes 字节流
     */
    void bachBindPush(byte[] bytes);
}
