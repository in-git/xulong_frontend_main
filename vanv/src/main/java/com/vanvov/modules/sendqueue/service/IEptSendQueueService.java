package com.vanvov.modules.sendqueue.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;

import java.util.List;

/**
 * @description 下发队列业务层接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface IEptSendQueueService extends IService<EptSendQueue> {
    /**
     * @param vo 查询条件
     */
    IPage<EptSendQueueVo> mListPage(EptSendQueueVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptSendQueueVo> mList(EptSendQueueVo vo);
}
