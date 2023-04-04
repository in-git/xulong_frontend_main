package com.vanvov.modules.platform.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.platform.domain.EptPlatform;
import com.vanvov.modules.platform.mapper.EptPlatformMapper;
import com.vanvov.modules.platform.service.IEptPlatformService;
import com.vanvov.modules.platform.vo.EptPlatformVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 平台注册信息业务层处理
 * @date 2023-04-04
 */
@Service
public class EptPlatformServiceImpl extends ServiceImpl<EptPlatformMapper, EptPlatform> implements IEptPlatformService {
    /**
     * 平台注册信息 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptPlatformVo> mListPage(EptPlatformVo vo) {
        IPage<EptPlatformVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPlatformVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPlatformVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptPlatformVo> mList(EptPlatformVo vo) {
        if (vo == null) new EptPlatformVo();
        List<EptPlatformVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
