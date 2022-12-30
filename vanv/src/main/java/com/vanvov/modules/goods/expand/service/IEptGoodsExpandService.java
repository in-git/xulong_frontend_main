package com.vanvov.modules.goods.expand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;

import java.util.List;

/**
 * @description 商品扩展属性业务层接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface IEptGoodsExpandService extends IService<EptGoodsExpand> {
    /**
     * @param vo 查询条件
     */
    IPage<EptGoodsExpandVo> mListPage(EptGoodsExpandVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsExpandVo> mList(EptGoodsExpandVo vo);
}
