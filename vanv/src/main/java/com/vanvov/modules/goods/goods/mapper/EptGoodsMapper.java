package com.vanvov.modules.goods.goods.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

/**
 * 商品信息Mapper接口
 *
 * @author vanv
 * @date 2021-10-09
 */
public interface EptGoodsMapper extends BaseMapperPlus<EptGoods> {

    Page<EptGoodsVo> listPage(Page<EptGoodsVo> page, @Param(Constants.QB) EptGoodsQueryBo bo);
    
    /**  
    * @author mds 
    * @DateTime 2021年10月13日 下午2:09:57 
    * @serverComment 
    *			查询所有商品信息
    * @return         
    */
    List<EptGoodsVo> findGoods();

    void updateTimesAdd(Long goodsId);
    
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
