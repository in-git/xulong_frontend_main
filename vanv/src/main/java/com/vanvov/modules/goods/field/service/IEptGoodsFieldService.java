package com.vanvov.modules.goods.field.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;

import java.util.List;

/**
 * @description 商品字段业务层接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface IEptGoodsFieldService extends IService<EptGoodsField> {
    /**
     * @param vo 查询条件
     */
    IPage<EptGoodsFieldVo> mListPage(EptGoodsFieldVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsFieldVo> mList(EptGoodsFieldVo vo);
}
