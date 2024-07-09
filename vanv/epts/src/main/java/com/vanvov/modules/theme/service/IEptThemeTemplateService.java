package com.vanvov.modules.theme.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import com.vanvov.modules.theme.vo.EptThemeTemplateVo;

/**
 * @author vanv
 * @version 1.0
 * @description 主题模板业务层接口
 * @date 2024-05-30
 */
public interface IEptThemeTemplateService extends ICommonService<EptThemeTemplate, EptThemeTemplateVo> {
    /**
     * 判断主题是否被引用
     *
     * @param id ID
     */
    void relations(Long[] id);
}
