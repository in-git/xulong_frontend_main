package com.vanvov.modules.common.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.domain.EptThemeTemplate;

import java.util.function.Function;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/7/4
 */
public interface IMediaService {
    /**
     * @param theme   主题
     * @param devices 设备
     */
    void render(EptThemeTemplate theme, ModuleConfigure configure, EptMediaDevice... devices);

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

    /**
     * @param ref  绑定商品
     * @param jo   默认模版
     * @param func 回调
     */
    <T> T refTemplate(EptGoods ref, EptTemplateSubs jo, Function<EptTemplateSubs, T> func);
}