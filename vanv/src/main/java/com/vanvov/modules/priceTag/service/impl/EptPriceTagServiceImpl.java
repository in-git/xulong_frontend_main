package com.vanvov.modules.priceTag.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层处理
 * @date 2022-12-25
 */
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {
    /**
     * 价签 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptPriceTagVo> mListPage(EptPriceTagVo vo) {
        IPage<EptPriceTagVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPriceTagVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPriceTagVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptPriceTagVo> mList(EptPriceTagVo vo) {
        if (vo == null) new EptPriceTagVo();
        List<EptPriceTagVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }
}
