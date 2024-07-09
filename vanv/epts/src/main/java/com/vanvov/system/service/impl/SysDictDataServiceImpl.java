package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.system.domain.SysDictData;
import com.vanvov.system.mapper.SysDictDataMapper;
import com.vanvov.system.service.ISysDictDataService;
import com.vanvov.system.vo.SysDictDataVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 字典数据业务层处理
 * @date 2024-07-09
 */
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements ISysDictDataService {
    /**
     * 字典数据 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<SysDictDataVo> mListPage(SysDictDataVo vo) {
        IPage<SysDictDataVo> page = new Page<>();
        if (vo == null) {
            vo = new SysDictDataVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<SysDictDataVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<SysDictDataVo> mList(SysDictDataVo vo) {
        if (vo == null) new SysDictDataVo();
        List<SysDictDataVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
