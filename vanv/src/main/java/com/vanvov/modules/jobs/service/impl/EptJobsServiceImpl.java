package com.vanvov.modules.jobs.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.mapper.EptJobsMapper;
import com.vanvov.modules.jobs.service.IEptJobsService;
import com.vanvov.modules.jobs.vo.EptJobsVo;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 计划任务业务层处理
 * @date 2023-05-23
 */
@Service
public class EptJobsServiceImpl extends ServiceImpl<EptJobsMapper, EptJobs> implements IEptJobsService {
    /**
     * 计划任务 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptJobsVo> mListPage(EptJobsVo vo) {
        IPage<EptJobsVo> page = new Page<>();
        if (vo == null) {
            vo = new EptJobsVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptJobsVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptJobsVo> mList(EptJobsVo vo) {
        if (vo == null) new EptJobsVo();
        List<EptJobsVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public String flatFields(EptJobsVo vo) {
        String details = vo.getDetails();
        if (!JSON.isValid(details)) throw new CustomI18nException("request.param.invalid");
        JSONObject object = JSON.parseObject(details);
        Map<String, Object> fields = object.getObject("fields", new TypeReference<Map<String, Object>>() {
        });
        Set<Map.Entry<String, Object>> entries = Optional.ofNullable(fields).map(Map::entrySet).orElse(new HashSet<>());
        Map<String, Object> map = entries.stream().filter(Objects::nonNull).filter(t -> StrUtils.isFloat(fields.get(t.getKey()))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        object.put("fields", map);
        return object.toString();
    }
}