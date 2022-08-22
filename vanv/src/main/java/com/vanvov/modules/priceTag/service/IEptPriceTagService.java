package com.vanvov.modules.priceTag.service;

import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.template.vo.TagPhotoVo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagAddBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * 价签管理Service接口
 *
 * @author vanv
 * @date 2021-10-12
 */
public interface IEptPriceTagService extends IServicePlus<EptPriceTag> {

    /**
     * 查询列表
     */
    TableDataInfo<EptPriceTagVo> queryPageList(EptPriceTagQueryBo bo);
    /**
     * 查询列表
     */
    List<EptPriceTagVo> queryList(EptPriceTagQueryBo bo);

    /**  
     * @author mds 
     * @DateTime 2021年10月12日 下午3:22:48 
     * @serverComment 
     *			验证商品条形码唯一
     * @param tagId
     * @param tagCode
     * @return         
     */
     boolean verifyTagCode(Long tagId, String tagCode);
     
     /**  
    * @author mds 
    * @DateTime 2021年10月13日 上午10:55:06 
    * @serverComment 
    *
	* @param tagsList        价签数据列表
	* @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
	* @param operName        操作用户
    * @return         
    */
    String importTags(List<EptPriceTagImportVo> tagsList, boolean updateSupport, String operName);
    
    /**  
    * @author mds 
    * @DateTime 2022年3月16日 上午10:22:08 
    * @serverComment 
    *			更新价签令牌
    * @param bo
    * @return         
    */
    boolean updatePriceTag(EptPriceTagEditBo bo);
    
    /**  
    * @author mds 
    * @DateTime 2022年3月17日 下午4:51:31 
    * @serverComment 
    *			更新价签图片
    * @param bo
    * @return         
    */
    boolean updatePriceTagPhoto(List<TagPhotoVo> tagPhotos);
}
