package com.vanvov.modules.sendqueue.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.mapper.EptSendQueueMapper;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.v2.common.annotation.GenParamValue;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列业务层处理
 * @date 2022-12-23
 */
@Service
public class EptSendQueueServiceImpl extends ServiceImpl<EptSendQueueMapper, EptSendQueue> implements IEptSendQueueService {
    /**
     * 下发队列 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptSendQueueVo> mListPage(EptSendQueueVo vo) {
        IPage<EptSendQueueVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSendQueueVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSendQueueVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptSendQueueVo> mList(EptSendQueueVo vo) {
        if (vo == null) new EptSendQueueVo();
        List<EptSendQueueVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
