package com.vanvov.modules.saas.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.mapper.EptSaasMapper;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description saas平台信息业务层处理
 * @date 2023-04-06
 */
@Service
public class EptSaasServiceImpl extends ServiceImpl<EptSaasMapper, EptSaas> implements IEptSaasService {
    /**
     * saas平台信息 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptSaasVo> mListPage(EptSaasVo vo) {
        IPage<EptSaasVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSaasVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSaasVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptSaasVo> mList(EptSaasVo vo) {
        if (vo == null) new EptSaasVo();
        List<EptSaasVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }
}
