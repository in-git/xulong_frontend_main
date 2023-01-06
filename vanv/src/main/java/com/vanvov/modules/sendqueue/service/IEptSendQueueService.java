package com.vanvov.modules.sendqueue.service;

import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.v2.common.service.ICommonService;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列业务层接口
 * @date 2022-12-23
 */
public interface IEptSendQueueService extends ICommonService<EptSendQueue, EptSendQueueVo> {

}
