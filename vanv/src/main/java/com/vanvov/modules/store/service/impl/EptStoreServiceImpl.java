package com.vanvov.modules.store.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 门店业务层处理
 * @date 2022-12-27
 */
@Service
public class EptStoreServiceImpl extends ServiceImpl<EptStoreMapper, EptStore> implements IEptStoreService {
    /**
     * 门店 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptStoreVo> mListPage(EptStoreVo vo) {
        IPage<EptStoreVo> page = new Page<>();
        if (vo == null) {
            vo = new EptStoreVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptStoreVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptStoreVo> mList(EptStoreVo vo) {
        if (vo == null) new EptStoreVo();
        List<EptStoreVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
