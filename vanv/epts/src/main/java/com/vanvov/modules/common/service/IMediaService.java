package com.vanvov.modules.common.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.domain.EptThemeTemplate;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/7/4
 */
public interface IMediaService {
    /**
     * 批量
     */
    void branch(ModuleConfigure configure, SFunction<EptMediaDevice, ?> column, Object... objects);

    /**
     * 主题下发
     *
     * @param theme 主题
     */
    void issued(EptThemeTemplate theme);

    /**
     * 组件下发
     *
     * @param component 组件
     */
    void issued(EptThemeComponent component);

    /**
     * 判断组件是否被引用
     *
     * @param componentIds 组件ID
     */
    void relations(Long[] componentIds);

}