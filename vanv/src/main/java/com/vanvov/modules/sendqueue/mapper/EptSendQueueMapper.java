package com.vanvov.modules.sendqueue.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.sendqueue.bo.EptSendQueueQueryBo;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import org.apache.ibatis.annotations.Param;

/**
 * 下发队列Mapper接口
 *
 * @author vanv
 * @date 2021-10-12
 */
public interface EptSendQueueMapper extends BaseMapperPlus<EptSendQueue> {

    Page<EptSendQueueVo> listPage(Page<EptSendQueueVo> page, @Param(Constants.QB) EptSendQueueQueryBo bo);

}
