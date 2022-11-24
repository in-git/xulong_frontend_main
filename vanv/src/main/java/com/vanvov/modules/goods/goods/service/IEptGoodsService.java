package com.vanvov.modules.goods.goods.service;

import com.google.zxing.WriterException;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

import java.io.IOException;
import java.util.List;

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

    /**
     * @author zsj
     * @param goodsId 商品标识
     * @return 是否成功更新
     * @DateTime 2022年10月27日 上午09:26
     * @serverComment
     *  根据（修改过其信息的）商品Id批量更新与之关联的价签的图片相关信息（随后下发、刷新价签设备）
     */
    boolean batchUpdateEPTbyGoodsId(Long goodsId) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException;

    /**
     * @author zsj
     * @DateTime 2021年11月24日
     * @serverComment
     *			根据条码获得商品信息
     * @return 查找到的对应的商品对象
     */
    EptGoodsVo findGoodsByBarcode(String barCode);
}
