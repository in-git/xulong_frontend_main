package com.vanvov.modules.template.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.v2.common.annotation.GenPageValue;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层处理
 * @date 2022-12-23
 */
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {
    /**
     * 模版 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenPageValue
    @Override
    public IPage<EptTemplateVo> mListPage(EptTemplateVo vo) {
        IPage<EptTemplateVo> page = new Page<>();
        if (vo == null) {
            vo = new EptTemplateVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptTemplateVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptTemplateVo> mList(EptTemplateVo vo) {
        if (vo == null) new EptTemplateVo();
        List<EptTemplateVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
