package com.vanvov.modules.goods.record.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.goods.record.domain.EptGoodsRecord;
import com.vanvov.modules.goods.record.mapper.EptGoodsRecordMapper;
import com.vanvov.modules.goods.record.service.IEptGoodsRecordService;
import com.vanvov.modules.goods.record.vo.EptGoodsRecordVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 变价记录业务层处理
 * @date 2024-04-16
 */
@Service
public class EptGoodsRecordServiceImpl extends ServiceImpl<EptGoodsRecordMapper, EptGoodsRecord> implements IEptGoodsRecordService {
    /**
     * 变价记录 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptGoodsRecordVo> mListPage(EptGoodsRecordVo vo) {
        IPage<EptGoodsRecordVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsRecordVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsRecordVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptGoodsRecordVo> mList(EptGoodsRecordVo vo) {
        if (vo == null) new EptGoodsRecordVo();
        List<EptGoodsRecordVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
