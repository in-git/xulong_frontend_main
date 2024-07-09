package com.vanvov.modules.theme.service;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.vo.EptThemeComponentVo;

/**
 * @author vanv
 * @version 1.0
 * @description 主题组件业务层接口
 * @date 2024-05-30
 */
public interface IEptThemeComponentService extends ICommonService<EptThemeComponent, EptThemeComponentVo> {
    /**
     * @param jo          模板数据
     * @param immediately 立即下发
     */
    EptThemeComponent saveTemplate(EptThemeComponentVo vo, JSONObject jo, Boolean immediately);
}
