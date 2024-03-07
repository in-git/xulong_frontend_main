package com.vanvov.modules.library.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.library.domain.EptResourceSize;
import com.vanvov.modules.library.mapper.EptResourceSizeMapper;
import com.vanvov.modules.library.service.IEptResourceSizeService;
import com.vanvov.modules.library.vo.EptResourceSizeVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 素材尺寸业务层处理
 * @date 2024-03-01
 */
@Service
public class EptResourceSizeServiceImpl extends ServiceImpl<EptResourceSizeMapper, EptResourceSize> implements IEptResourceSizeService {
    /**
     * 素材尺寸 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptResourceSizeVo> mListPage(EptResourceSizeVo vo) {
        IPage<EptResourceSizeVo> page = new Page<>();
        if (vo == null) {
            vo = new EptResourceSizeVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptResourceSizeVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptResourceSizeVo> mList(EptResourceSizeVo vo) {
        if (vo == null) new EptResourceSizeVo();
        List<EptResourceSizeVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
