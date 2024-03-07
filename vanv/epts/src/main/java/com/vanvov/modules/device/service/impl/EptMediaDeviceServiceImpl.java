package com.vanvov.modules.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.mapper.EptMediaDeviceMapper;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description LCD设备业务层处理
 * @date 2024-03-01
 */
@Service
public class EptMediaDeviceServiceImpl extends ServiceImpl<EptMediaDeviceMapper, EptMediaDevice> implements IEptMediaDeviceService {
    /**
     * LCD设备 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public IPage<EptMediaDeviceVo> mListPage(EptMediaDeviceVo vo) {
        IPage<EptMediaDeviceVo> page = new Page<>();
        if (vo == null) {
            vo = new EptMediaDeviceVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptMediaDeviceVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public List<EptMediaDeviceVo> mList(EptMediaDeviceVo vo) {
        if (vo == null) new EptMediaDeviceVo();
        List<EptMediaDeviceVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}