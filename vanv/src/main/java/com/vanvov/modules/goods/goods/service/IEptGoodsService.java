package com.vanvov.modules.goods.goods.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.v2.excel.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.v2.excel.vo.EptGoodsPriceUpdate;

import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层接口
 * @date 2022-12-23
 */
public interface IEptGoodsService extends IService<EptGoods> {
    /**
     * @param vo 查询条件
     */
    IPage<EptGoodsVo> mListPage(EptGoodsVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsVo> mList(EptGoodsVo vo);

    /**
     * @param obj 商品本地信息
     * @return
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
}
