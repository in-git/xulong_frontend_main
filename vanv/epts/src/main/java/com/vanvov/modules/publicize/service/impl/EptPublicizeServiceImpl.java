package com.vanvov.modules.publicize.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.modules.publicize.mapper.EptPublicizeMapper;
import com.vanvov.modules.publicize.service.IEptPublicizeService;
import com.vanvov.modules.publicize.vo.EptPublicizeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 广告投放业务层处理
 * @date 2024-05-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPublicizeServiceImpl extends ServiceImpl<EptPublicizeMapper, EptPublicize> implements IEptPublicizeService {
    private final TokenService tokenService;
    private final IEptMediaDeviceService iEptMediaDeviceService;

    /**
     * 广告投放 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptPublicizeVo> mListPage(EptPublicizeVo vo) {
        IPage<EptPublicizeVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPublicizeVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPublicizeVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptPublicizeVo> mList(EptPublicizeVo vo) {
        if (vo == null) new EptPublicizeVo();
        List<EptPublicizeVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }
}
