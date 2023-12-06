package com.vanvov.modules.template.service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.core.domain.LoginUser;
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
     * 模版市场
     */
    IPage<EptTemplateVo> templateMarket(EptTemplateVo vo);

    /**
     * 更新/保存模板
     *
     * @param vo          注解获取门店参数
     * @param jo          模板数据
     * @param immediately 是否立即下发
     */
    EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo, Boolean immediately);

    /**
     * @param vo 查询条件
     */
    IPage<EptTemplateVo> copyTemplateList(EptTemplateVo vo);

    /**
     * 执行拷贝并创建预览
     *
     * @param list   模板列表
     * @param deptId 拷贝到目标门店ID
     */
    int invokeCopyTemplate(List<EptTemplate> list, Long deptId);

    /**
     * 拷贝模版
     *
     * @param id 待拷贝模版ID集合
     */
    int copyTemplate(EptTemplateVo vo, Serializable... id);

    /**
     * 获取关联模版
     *
     * @param id 主模版ID
     */
    List<Map<String, String>> refTemplate(Serializable id);

    /**
     * @param id 商品ID
     */
    void permission(LoginUser loginUser, Long id);

    /**
     * 无权限操作列表
     */
    void permissions(LoginUser loginUser, Long[] id);
}