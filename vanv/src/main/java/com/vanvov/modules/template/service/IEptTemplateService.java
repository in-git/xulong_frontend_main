package com.vanvov.modules.template.service;

import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.bo.EptTemplateAddBo;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * 模板管理Service接口
 *
 * @author vanv
 * @date 2022-03-11
 */
public interface IEptTemplateService extends IServicePlus<EptTemplate> {

    /**
     * 查询列表
     */
    TableDataInfo<EptTemplateVo> queryPageList(EptTemplateQueryBo bo);
    /**
     * 查询列表
     */
    List<EptTemplateVo> queryList(EptTemplateQueryBo bo);
    
    /**  
    * @author mds 
    * @DateTime 2022年3月16日 上午11:06:07 
    * @serverComment 
    *			保存模板信息
    * @param bean
    * @return         
    */
    boolean saveTemplate(EptTemplate bean);
    
    /**  
    * @author mds 
    * @DateTime 2022年3月16日 上午11:06:41 
    * @serverComment 
    *			更新模板信息
    * @param bo
    * @return         
    */
    boolean updateTemplate(EptTemplateEditBo bo);

}
