package com.vanvov.modules.goods.goods.service;

import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层接口
 * @date 2022-12-23
 */
public interface IEptGoodsService extends ICommonService<EptGoods, EptGoodsVo> {
    /**
     * @param obj 商品本地信息
     */
    EptGoodsVo getGoods(EptGoods obj);

    /**
     * 批量改价
     *
     * @param sysUser 用户
     * @param bytes   表格数据
     */
    String priceUpdate(SysUser sysUser, byte[] bytes) throws IOException;

    /**
     * @param sysUser 用户
     * @param bytes   表格数据
     */
    String goodsUpdate(SysUser sysUser, byte[] bytes) throws IOException;

    /**
     * saas批量新增
     *
     * @param list 商品数据
     */
    Map<String, Object> saasGoodsList(EptGoodsVo vo, List<EptGoodsVo> list);

    /**
     * saas批量改价
     *
     * @param list 商品数据
     */
    Map<String, Object> saasGoodsPriceList(EptGoodsVo vo, List<EptGoodsVo> list);
}
