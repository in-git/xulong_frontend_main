package com.vanvov.modules.template.service;

import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.v2.common.service.ICommonService;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层接口
 * @date 2022-12-23
 */
public interface IEptTemplateService extends ICommonService<EptTemplate, EptTemplateVo> {
    /**
     * 保存模板
     *
     * @param vo 多门店参数
     * @param jo 模板数据
     */
    EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo);

    /**
     * 批量下发
     *
     * @param template 模板
     * @param json     模板数据
     */
    void batchPush(EptTemplate template, EptTemplateJson json);

}
