package com.vanvov.modules.saas.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.vo.EptSaasMapVo;

import java.security.NoSuchAlgorithmException;

/**
 * @author vanv
 * @version 1.0
 * @description 平台注册信息业务层接口
 * @date 2023-04-06
 */
public interface IEptSaasMapService extends ICommonService<EptSaasMap, EptSaasMapVo> {
    /**
     * 激活注册
     *
     * @param param 商户
     */
    String active(EptSaasMapVo param);

    /**
     * @param map 商户
     */
    void notice(EptSaasMap map) throws NoSuchAlgorithmException;

    /**
     * 通知重推
     */
    void noticeRetry();
}
