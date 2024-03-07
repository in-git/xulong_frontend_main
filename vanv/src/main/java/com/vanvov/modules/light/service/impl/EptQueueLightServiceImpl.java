package com.vanvov.modules.light.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.light.domain.EptQueueLight;
import com.vanvov.modules.light.mapper.EptQueueLightMapper;
import com.vanvov.modules.light.service.IEptQueueLightService;
import com.vanvov.modules.light.vo.EptQueueLightVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 闪灯记录业务层处理
 * @date 2024-03-01
 */
@Service
public class EptQueueLightServiceImpl extends ServiceImpl<EptQueueLightMapper, EptQueueLight> implements IEptQueueLightService {
    /**
     * 闪灯记录 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptQueueLightVo> mListPage(EptQueueLightVo vo) {
        IPage<EptQueueLightVo> page = new Page<>();
        if (vo == null) {
            vo = new EptQueueLightVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptQueueLightVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptQueueLightVo> mList(EptQueueLightVo vo) {
        if (vo == null) new EptQueueLightVo();
        List<EptQueueLightVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
