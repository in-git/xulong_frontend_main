package com.vanvov.modules.resolution.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.mapper.EptResolutionMapper;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.v2.common.annotation.GenParamValue;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 尺寸业务层处理
 * @date 2022-12-23
 */
@Service
public class EptResolutionServiceImpl extends ServiceImpl<EptResolutionMapper, EptResolution> implements IEptResolutionService {
    /**
     * 尺寸 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptResolutionVo> mListPage(EptResolutionVo vo) {
        IPage<EptResolutionVo> page = new Page<>();
        if (vo == null) {
            vo = new EptResolutionVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptResolutionVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptResolutionVo> mList(EptResolutionVo vo) {
        if (vo == null) new EptResolutionVo();
        List<EptResolutionVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
