package com.vanvov.modules.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.mapper.EptResourceLibraryMapper;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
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
    private final EptStoreMapper eptStoreMapper;
    private final TokenService tokenService;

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
    public int sync(Long from, Long to) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();

        LambdaQueryWrapper<EptStore> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptStore::getStoreNo).eq(EptStore::getId, from).eq(EptStore::getParentId, deptId);
        if (eptStoreMapper.selectOne(tWrapper) == null) {
            throw new CustomI18nException("sys.no.permission", from);
        }

        tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptStore::getStoreNo).eq(EptStore::getId, to).eq(EptStore::getParentId, deptId);
        if (eptStoreMapper.selectOne(tWrapper) == null) {
            throw new CustomI18nException("sys.no.permission", to);
        }

        // 来源素材
        LambdaQueryWrapper<EptResourceLibrary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptResourceLibrary::getDeptId, from);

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
        // 过滤掉已存在的素材
        List<EptResourceLibrary> libraryList = libraries.stream()
                .filter(t -> !strings.contains(t.getName()))
                .peek(t -> {
                    t.setResId(null);
                    t.setUpdateTime(null);
                    t.setCreateTime(new Date());
                    t.setDeptId(to);
                }).collect(Collectors.toList());

        if (libraryList.isEmpty()) return 0;
        // 拷贝素材引用
        if (saveBatch(libraryList)) return libraryList.size();

        return 0;
    }
}