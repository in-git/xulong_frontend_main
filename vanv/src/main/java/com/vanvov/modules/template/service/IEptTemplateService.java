package com.vanvov.modules.template.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.EptTemplateVo;

import java.util.List;

/**
 * @description 模版业务层接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface IEptTemplateService extends IService<EptTemplate> {
    /**
     * @param vo 查询条件
     */
    IPage<EptTemplateVo> mListPage(EptTemplateVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptTemplateVo> mList(EptTemplateVo vo);
}
