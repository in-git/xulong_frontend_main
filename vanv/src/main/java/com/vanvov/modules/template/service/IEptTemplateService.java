package com.vanvov.modules.template.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.vo.EptTemplateVo;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层接口
 * @date 2022-12-23
 */
public interface IEptTemplateService extends ICommonService<EptTemplate, EptTemplateVo> {
    /**
     * 更新/保存模板
     *
     * @param immediately 是否立即下发
     * @param vo          注解获取门店参数
     * @param jo          模板数据
     */
    EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo, Boolean immediately);

    /**
     * @param vo 查询条件
     */
    IPage<EptTemplateVo> copyTemplateList(EptTemplateVo vo);

    /**
     * 执行拷贝
     *
     * @param list   模板列表
     * @param deptId 目标门店
     */
    int invokeCopyTemplate(List<EptTemplate> list, Long deptId);

    /**
     * @param id 待复制模版的ID
     */
    long copyTemplate(EptTemplateVo vo, Serializable... id);

    /**
     * 读取关联模版
     *
     * @param id 模版ID
     */
    List<Map<String, String>> getTemplateList(Serializable id);
}