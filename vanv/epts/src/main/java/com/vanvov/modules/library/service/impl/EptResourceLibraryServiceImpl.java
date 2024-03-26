package com.vanvov.modules.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.mapper.EptResourceLibraryMapper;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 素材库业务层处理
 * @date 2024-03-01
 */
@Service
public class EptResourceLibraryServiceImpl extends ServiceImpl<EptResourceLibraryMapper, EptResourceLibrary> implements IEptResourceLibraryService {
    /**
     * 素材库 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public IPage<EptResourceLibraryVo> mListPage(EptResourceLibraryVo vo) {
        IPage<EptResourceLibraryVo> page = new Page<>();
        if (vo == null) {
            vo = new EptResourceLibraryVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptResourceLibraryVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public List<EptResourceLibraryVo> mList(EptResourceLibraryVo vo) {
        if (vo == null) new EptResourceLibraryVo();
        List<EptResourceLibraryVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @GenParamValue
    @Override
    public boolean reject(EptResourceLibraryVo library) {
        LambdaUpdateWrapper<EptResourceLibrary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptResourceLibrary::getStatus, "2").set(EptResourceLibrary::getReason, library.getReason())
                .eq(EptResourceLibrary::getStatus, "1").eq(EptResourceLibrary::getDeptId, library.getDeptId()).eq(EptResourceLibrary::getResId, library.getResId());
        return baseMapper.update(wrapper) > 0;
    }

    @Override
    public boolean through(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return false;
        }
        LambdaUpdateWrapper<EptResourceLibrary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptResourceLibrary::getStatus, "0")
                .eq(EptResourceLibrary::getStatus, "1").eq(ids.length == 1, EptResourceLibrary::getResId, ids[0]).in(ids.length > 1, EptResourceLibrary::getResId, Arrays.asList(ids));
        return baseMapper.update(wrapper) > 0;
    }
}