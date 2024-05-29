package com.vanvov.modules.library.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.http.HttpHelper;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.mapper.EptResourceLibraryMapper;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 素材库业务层处理
 * @date 2024-03-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EptResourceLibraryServiceImpl extends ServiceImpl<EptResourceLibraryMapper, EptResourceLibrary> implements IEptResourceLibraryService {
    @Resource(name = "aliOss")
    private OSS oss;
    private final AliProperties properties;
    private final EptStoreMapper eptStoreMapper;
    private final TokenService tokenService;
    private volatile int minute;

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
    public <T> T md5Hex(@NotNull EptResourceLibraryVo vo, Function<EptResourceLibraryVo, T> func) {
        String uri = vo.getUri();

        String md5Hex = "";
        if (uri == null || uri.isEmpty() || !StrUtils.isURL(uri)) {
            vo.setMd5(md5Hex);
            return func.apply(vo);
        }
        try {
            String endpoint = properties.getOssEndpoint();
            if (!uri.contains(endpoint)) {
                md5Hex = HttpHelper.remoteFile(uri, DigestUtils::md5Hex);
            } else {
                int i = uri.lastIndexOf(endpoint) + endpoint.length() + 1;
                String substring = uri.substring(i);
                ObjectMetadata metadata = oss.getObjectMetadata(properties.getBucket(), substring);
                md5Hex = metadata.getETag();
            }
        } catch (OSSException | ClientException ignored) {
        }
        vo.setMd5(md5Hex.toLowerCase());
        return func.apply(vo);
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

    @Override
    public void auto_through(int num) {
        LocalDateTime time = LocalDateTime.now();

        if (time.getMinute() != minute) {
            minute = time.getMinute();
            // N分钟前
            time = time.minusMinutes(num <= 0 ? 5 : num);

            LambdaQueryWrapper<EptResourceLibrary> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptResourceLibrary::getResId, EptResourceLibrary::getName, EptResourceLibrary::getReason)/*.isNull(EptResourceLibrary::getReason)*/.eq(EptResourceLibrary::getStatus, "1").lt(EptResourceLibrary::getCreateTime, time);

            List<EptResourceLibrary> libraries = baseMapper.selectList(wrapper);
            if (libraries == null || libraries.isEmpty()) return;

            libraries = libraries.stream().filter(t -> StringUtils.isBlank(t.getReason())).collect(Collectors.toList());
            if (libraries.isEmpty()) return;

            List<Long> list = libraries.stream().map(EptResourceLibrary::getResId).collect(Collectors.toList());

            LambdaUpdateWrapper<EptResourceLibrary> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptResourceLibrary::getStatus, "0").in(EptResourceLibrary::getResId, list);
            if (baseMapper.update(updateWrapper) > 0) {
                Set<String> strings = libraries.stream().map(EptResourceLibrary::getName).collect(Collectors.toSet());
                log.info("auto through: {}", strings);
            }
        }
    }
}