package com.vanvov.modules.sendqueue.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.common.service.ICommonMapper;
import com.vanvov.modules.sendqueue.domain.EptSendQueueH;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.sendqueue.vo.SendQueueGroup;
import org.apache.ibatis.annotations.Param;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列Mapper接口
 * @date 2022-12-23
 */
public interface EptSendQueueHMapper extends ICommonMapper<EptSendQueueH, EptSendQueueVo> {

    /**
     * 按批次查询
     */
    IPage<SendQueueGroup> groupsList(IPage<EptSendQueueVo> page, @Param("ew") EptSendQueueVo vo);
}
