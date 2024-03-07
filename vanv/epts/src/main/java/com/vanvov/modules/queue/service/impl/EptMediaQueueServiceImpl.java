package com.vanvov.modules.queue.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.mapper.EptMediaQueueMapper;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
import com.vanvov.modules.queue.vo.EptMediaQueueVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description LCD下发记录业务层处理
 * @date 2024-03-01
 */
@Service
public class EptMediaQueueServiceImpl extends ServiceImpl<EptMediaQueueMapper, EptMediaQueue> implements IEptMediaQueueService {
    /**
     * LCD下发记录 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptMediaQueueVo> mListPage(EptMediaQueueVo vo) {
        IPage<EptMediaQueueVo> page = new Page<>();
        if (vo == null) {
            vo = new EptMediaQueueVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptMediaQueueVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptMediaQueueVo> mList(EptMediaQueueVo vo) {
        if (vo == null) new EptMediaQueueVo();
        List<EptMediaQueueVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
