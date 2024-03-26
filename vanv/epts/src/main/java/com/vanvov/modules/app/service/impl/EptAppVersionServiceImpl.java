package com.vanvov.modules.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.app.domain.EptAppVersion;
import com.vanvov.modules.app.mapper.EptAppVersionMapper;
import com.vanvov.modules.app.service.IEptAppVersionService;
import com.vanvov.modules.app.vo.EptAppVersionVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description APP版本信息业务层处理
 * @date 2024-03-25
 */
@Service
public class EptAppVersionServiceImpl extends ServiceImpl<EptAppVersionMapper, EptAppVersion> implements IEptAppVersionService {
    /**
     * APP版本信息 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptAppVersionVo> mListPage(EptAppVersionVo vo) {
        IPage<EptAppVersionVo> page = new Page<>();
        if (vo == null) {
            vo = new EptAppVersionVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptAppVersionVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptAppVersionVo> mList(EptAppVersionVo vo) {
        if (vo == null) new EptAppVersionVo();
        List<EptAppVersionVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public EptAppVersionVo latest(String platform, Integer integer) {
        LambdaQueryWrapper<EptAppVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptAppVersion::getPlatform, platform).gt(EptAppVersion::getVersion, integer).orderByDesc(EptAppVersion::getCreateTime);
        EptAppVersion version = baseMapper.selectList(wrapper).stream().findFirst().orElse(null);
        if (version == null) return null;
        return CglibBeanCopierUtils.copyProperties(version, EptAppVersionVo.class);
    }
}
