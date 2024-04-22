package com.vanvov.modules.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.mapper.EptResourceLibraryMapper;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 素材库业务层处理
 * @date 2024-03-01
 */
@RequiredArgsConstructor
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

    @Override
    public boolean reject(EptResourceLibraryVo library) {
        LambdaUpdateWrapper<EptResourceLibrary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptResourceLibrary::getStatus, "2").set(EptResourceLibrary::getReason, library.getReason())
                .eq(EptResourceLibrary::getStatus, "1").eq(EptResourceLibrary::getResId, library.getResId());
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

    @Override
    public int sync(Long deptId, Long parentId) {
        List<Long> parents = new ArrayList<>();
        parents.add(0L);

        if (parentId != null && parentId != 0L) {
            parents.add(parentId);
        }

        // 公共素材&父门店共享素材
        LambdaQueryWrapper<EptResourceLibrary> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(EptResourceLibrary::getDeptId, parents).eq(EptResourceLibrary::getShare, "1");

        List<EptResourceLibrary> libraries = baseMapper.selectList(wrapper);
        if (libraries == null || libraries.isEmpty()) {
            return 0;
        }

        // 本门店素材
        LambdaQueryWrapper<EptResourceLibrary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptResourceLibrary::getName).eq(EptResourceLibrary::getDeptId, deptId);
        List<EptResourceLibrary> resourceLibraries = baseMapper.selectList(queryWrapper);
        resourceLibraries = resourceLibraries == null ? new ArrayList<>() : resourceLibraries;
        Set<String> strings = resourceLibraries.stream().map(EptResourceLibrary::getName).collect(Collectors.toSet());

        List<EptResourceLibrary> libraryList = libraries.stream()
                .filter(t -> !strings.contains(t.getName()))
                .peek(t -> {
                    t.setResId(null);
                    t.setUpdateTime(null);
                    t.setCreateTime(new Date());
                    t.setDeptId(deptId);
                }).collect(Collectors.toList());

        if (saveBatch(libraryList)) return libraryList.size();
        return 0;
    }
}