package com.vanvov.modules.goods.expand.service;

import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandQueryBo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandAddBo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * 商品扩展信息Service接口
 *
 * @author vanv
 * @date 2021-10-18
 */
public interface IEptGoodsExpandService extends IServicePlus<EptGoodsExpand> {

    /**
     * 查询列表
     */
    TableDataInfo<EptGoodsExpandVo> queryPageList(EptGoodsExpandQueryBo bo);
    /**
     * 查询列表
     */
    List<EptGoodsExpandVo> queryList(EptGoodsExpandQueryBo bo);

    /**
     * 查询商品扩展字段
     * @param goodsId 商品Id
     * @param unionAll 是否查询新增字段
     * @return
     */
    List<EptGoodsExpandVo> findExpandGoodsId(Long goodsId, boolean unionAll);

}
