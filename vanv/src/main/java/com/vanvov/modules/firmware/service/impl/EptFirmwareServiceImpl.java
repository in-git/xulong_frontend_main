package com.vanvov.modules.firmware.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.firmware.domain.EptFirmware;
import com.vanvov.modules.firmware.mapper.EptFirmwareMapper;
import com.vanvov.modules.firmware.service.IEptFirmwareService;
import com.vanvov.modules.firmware.vo.EptFirmwareVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 固件版本业务层处理
 * @date 2023-02-06
 */
@Service
public class EptFirmwareServiceImpl extends ServiceImpl<EptFirmwareMapper, EptFirmware> implements IEptFirmwareService {
    /**
     * 固件版本 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptFirmwareVo> mListPage(EptFirmwareVo vo) {
        IPage<EptFirmwareVo> page = new Page<>();
        if (vo == null) {
            vo = new EptFirmwareVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptFirmwareVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptFirmwareVo> mList(EptFirmwareVo vo) {
        if (vo == null) new EptFirmwareVo();
        List<EptFirmwareVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
