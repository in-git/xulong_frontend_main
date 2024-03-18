package com.vanvov.modules.app.service;

import com.vanvov.modules.app.domain.EptAppVersion;
import com.vanvov.modules.app.vo.EptAppVersionVo;
import com.vanvov.modules.common.service.ICommonService;

/**
 * @author vanv
 * @version 1.0
 * @description APP版本信息业务层接口
 * @date 2024-03-25
 */
public interface IEptAppVersionService extends ICommonService<EptAppVersion, EptAppVersionVo> {
    /**
     * 指定平台最新版本号
     *
     * @param platform 平台
     * @param integer  版本号
     */
    EptAppVersionVo latest(String platform, Integer integer);
}
