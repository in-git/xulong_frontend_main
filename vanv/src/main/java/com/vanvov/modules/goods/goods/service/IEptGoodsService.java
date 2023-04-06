package com.vanvov.modules.goods.goods.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceUpdate;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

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
     * 批量修改价格
     *
     * @param goodsList       改价数据
     * @param isUpdateSupport 是否支持更新
     * @param opera           操作人
     */
    String batchChangePrice(List<EptGoodsPriceUpdate> goodsList, boolean isUpdateSupport, String opera);

    /**
     * 导入数据
     *
     * @param goodsList       商品数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param username        操作用户
     * @return 结果
     */
    String importGoods(List<EptGoodsImportTemplateVo> goodsList, boolean isUpdateSupport, String username);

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
