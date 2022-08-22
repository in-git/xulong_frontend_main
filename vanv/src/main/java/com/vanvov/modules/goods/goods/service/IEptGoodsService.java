package com.vanvov.modules.goods.goods.service;

import java.util.List;

import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

/**
 * 商品信息Service接口
 *
 * @author vanv
 * @date 2021-10-09
 */
public interface IEptGoodsService extends IServicePlus<EptGoods> {

    /**
     * 查询列表
     */
    TableDataInfo<EptGoodsVo> queryPageList(EptGoodsQueryBo bo);
    /**
     * 查询列表
     */
    List<EptGoodsVo> queryList(EptGoodsQueryBo bo);
    
    /**  
    * @author mds 
    * @DateTime 2021年10月13日 下午2:03:31 
    * @serverComment 
    *			查询所有商品
    * @return         
    */
    List<EptGoodsVo> findGoods();
    
    /**
     * 导入数据
     *
     * @param goodsList        商品数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importGoods(List<EptGoodsImportTemplateVo> goodsList, Boolean isUpdateSupport, String operName);
    
    /**  
    * @author mds 
    * @DateTime 2021年10月12日 下午1:57:31 
    * @serverComment 
    *			批量修改价格
    * @param goodsList
    * @param isUpdateSupport
    * @param operName
    * @return         
    */
    String batchChangePrice(List<EptGoodsPriceTemplateVo> goodsList, Boolean isUpdateSupport, String operName);
    
    
    /**  
    * @author mds 
    * @DateTime 2021年10月12日 下午3:22:48 
    * @serverComment 
    *			验证商品条形码唯一
    * @param goodsId
    * @param barCode
    * @return         
    */
    boolean verifyBarCode(Long goodsId, String barCode);

    /**  
    * @author mds 
    * @DateTime 2022年3月17日 下午5:09:43 
    * @serverComment 
    *			通过模板Id获取商品信息
    * @param templateId
    * @return         
    */
    List<EptGoodsVo> findGoodsByTemplateId(Long templateId);
}
