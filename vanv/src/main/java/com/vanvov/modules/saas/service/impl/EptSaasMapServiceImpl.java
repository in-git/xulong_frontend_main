package com.vanvov.modules.saas.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.mapper.EptSaasMapMapper;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 平台注册信息业务层处理
 * @author vanv
 * @date 2023-04-06
 * @version 1.0
 */
@Service
public class EptSaasMapServiceImpl extends ServiceImpl<EptSaasMapMapper, EptSaasMap> implements IEptSaasMapService {
    /**
     * 平台注册信息 分页查询接口
     * @param vo 查询条件
     */
    @Override
    public IPage<EptSaasMapVo> mListPage(EptSaasMapVo vo) {
        IPage<EptSaasMapVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSaasMapVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSaasMapVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptSaasMapVo> mList(EptSaasMapVo vo) {
        if (vo == null) new EptSaasMapVo();
        List<EptSaasMapVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
