package com.vanvov.modules.priceTag.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;

import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层接口
 * @date 2022-12-25
 */
public interface IEptPriceTagService extends IService<EptPriceTag> {
    /**
     * @param vo 查询条件
     */
    IPage<EptPriceTagVo> mListPage(EptPriceTagVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptPriceTagVo> mList(EptPriceTagVo vo);
}
