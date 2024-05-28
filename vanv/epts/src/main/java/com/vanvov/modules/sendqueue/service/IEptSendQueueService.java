package com.vanvov.modules.sendqueue.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagQueues;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.sendqueue.vo.SendQueueGroup;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列业务层接口
 * @date 2022-12-23
 */
public interface IEptSendQueueService extends ICommonService<EptSendQueue, EptSendQueueVo> {
    /**
     * 按批次重发
     *
     * @param batch 批次号
     */
    int reissue(String batch);

    /**
     * 根据选中ID补发
     */
    int reissue(Long... queueId);

    /**
     * N分钟以内补发
     *
     * @param time 分钟
     */
    int reissue(Integer time);

    /**
     * @param queue   队列
     * @param photo   图片链接
     * @param trigger 下发来源
     */
    boolean issued(EptSendQueue queue, String photo, String trigger);

    /**
     * 批量推送
     *
     * @param queue 队列
     */
    boolean issued(PriceTagQueues queue);

    /**
     * 按批次查询
     */
    IPage<SendQueueGroup> groupsList(EptSendQueueVo vo);

    /**
     * @param num 将N天前的数据移动到历史表
     */
    void moveToHistory(int num);
}