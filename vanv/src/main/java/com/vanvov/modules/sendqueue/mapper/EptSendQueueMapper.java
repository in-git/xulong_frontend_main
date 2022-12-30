package com.vanvov.modules.sendqueue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 下发队列Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptSendQueueMapper extends BaseMapper<EptSendQueue> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptSendQueueVo> mListPage(IPage<EptSendQueueVo> page, @Param("ew") EptSendQueueVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptSendQueueVo> mListPage(@Param("ew") EptSendQueueVo vo);
}
