package com.vanvov.modules.theme.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.mapper.EptMediaDeviceMapper;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import com.vanvov.modules.theme.mapper.EptThemeTemplateMapper;
import com.vanvov.modules.theme.service.IEptThemeTemplateService;
import com.vanvov.modules.theme.vo.EptThemeTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 主题模板业务层处理
 * @date 2024-05-30
 */
@Service
public class EptThemeTemplateServiceImpl extends ServiceImpl<EptThemeTemplateMapper, EptThemeTemplate> implements IEptThemeTemplateService {
    @Autowired
    private EptMediaDeviceMapper deviceMapper;

    /**
     * 主题模板 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptThemeTemplateVo> mListPage(EptThemeTemplateVo vo) {
        IPage<EptThemeTemplateVo> page = new Page<>();
        if (vo == null) {
            vo = new EptThemeTemplateVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptThemeTemplateVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }


    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptThemeTemplateVo> mList(EptThemeTemplateVo vo) {
        if (vo == null) new EptThemeTemplateVo();
        List<EptThemeTemplateVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public void relations(Long[] id) {
        LambdaQueryWrapper<EptThemeTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptThemeTemplate::getThemeName, EptThemeTemplate::getThemeId)
                .eq(id.length == 1, EptThemeTemplate::getThemeId, id[0])
                .in(id.length > 1, EptThemeTemplate::getThemeId, Arrays.asList(id));
        List<EptThemeTemplate> templates = baseMapper.selectList(queryWrapper);
        if (templates == null || templates.isEmpty()) return;
        // 模板
        Map<Long, String> mTemplates = templates.stream().collect(Collectors.toMap(EptThemeTemplate::getThemeId, EptThemeTemplate::getThemeName));

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getMediaId, EptMediaDevice::getTemplateId)
                .eq(id.length == 1, EptMediaDevice::getTemplateId, id[0])
                .in(id.length > 1, EptMediaDevice::getTemplateId, Arrays.asList(id));
        List<EptMediaDevice> devices = deviceMapper.selectList(wrapper);
        if (devices == null || devices.isEmpty()) return;
        // 设备
        Map<Long, List<EptMediaDevice>> mDevices = devices.stream().collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<Long, List<EptMediaDevice>> entry : mDevices.entrySet()) {
            builder.append(mTemplates.get(entry.getKey())).append("[").append(entry.getValue().stream().map(EptMediaDevice::getMediaId).collect(Collectors.joining(","))).append("] ");
        }

        throw new CustomI18nException("data.relations.msg", builder);
    }
}
