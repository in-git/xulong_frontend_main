package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.system.domain.SysDictType;
import com.vanvov.system.mapper.SysDictTypeMapper;
import com.vanvov.system.service.ISysDictTypeService;
import com.vanvov.system.vo.SysDictTypeVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 字典类型业务层处理
 * @date 2024-07-09
 */
@Service
public class SysDictTypeServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> implements ISysDictTypeService {
    /**
     * 字典类型 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<SysDictTypeVo> mListPage(SysDictTypeVo vo) {
        IPage<SysDictTypeVo> page = new Page<>();
        if (vo == null) {
            vo = new SysDictTypeVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<SysDictTypeVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<SysDictTypeVo> mList(SysDictTypeVo vo) {
        if (vo == null) new SysDictTypeVo();
        List<SysDictTypeVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
