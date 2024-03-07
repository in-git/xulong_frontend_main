package com.vanvov.modules.upgrade.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.upgrade.domain.EptQueueUpgrade;
import com.vanvov.modules.upgrade.mapper.EptQueueUpgradeMapper;
import com.vanvov.modules.upgrade.service.IEptQueueUpgradeService;
import com.vanvov.modules.upgrade.vo.EptQueueUpgradeVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 升级记录业务层处理
 * @date 2024-03-01
 */
@Service
public class EptQueueUpgradeServiceImpl extends ServiceImpl<EptQueueUpgradeMapper, EptQueueUpgrade> implements IEptQueueUpgradeService {
    /**
     * 升级记录 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptQueueUpgradeVo> mListPage(EptQueueUpgradeVo vo) {
        IPage<EptQueueUpgradeVo> page = new Page<>();
        if (vo == null) {
            vo = new EptQueueUpgradeVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptQueueUpgradeVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptQueueUpgradeVo> mList(EptQueueUpgradeVo vo) {
        if (vo == null) new EptQueueUpgradeVo();
        List<EptQueueUpgradeVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
