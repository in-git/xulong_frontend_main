package com.vanvov.modules.template.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.template.vo.EptTemplateVo;
import org.apache.ibatis.annotations.Param;

/**
 * 模板管理Mapper接口
 *
 * @author vanv
 * @date 2022-03-11
 */
public interface EptTemplateMapper extends BaseMapperPlus<EptTemplate> {

    Page<EptTemplateVo> listPage(Page<EptTemplateVo> page, @Param(Constants.QB) EptTemplateQueryBo bo);

}
