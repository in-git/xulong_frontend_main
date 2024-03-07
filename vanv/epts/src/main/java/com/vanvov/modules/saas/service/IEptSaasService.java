package com.vanvov.modules.saas.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.vo.EptSaasVo;

/**
 * @author vanv
 * @version 1.0
 * @description saas平台信息业务层接口
 * @date 2023-04-06
 */
public interface IEptSaasService extends ICommonService<EptSaas, EptSaasVo> {

    EptSaasVo createSaas(EptSaasVo saas);

}
