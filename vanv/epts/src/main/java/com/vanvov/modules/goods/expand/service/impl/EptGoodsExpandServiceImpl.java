package com.vanvov.modules.goods.expand.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.mapper.EptGoodsExpandMapper;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 商品扩展属性业务层处理
 * @date 2022-12-23
 */
@Service
public class EptGoodsExpandServiceImpl extends ServiceImpl<EptGoodsExpandMapper, EptGoodsExpand> implements IEptGoodsExpandService {
    /**
     * 商品扩展属性 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptGoodsExpandVo> mListPage(EptGoodsExpandVo vo) {
        IPage<EptGoodsExpandVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsExpandVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsExpandVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptGoodsExpandVo> mList(EptGoodsExpandVo vo) {
        if (vo == null) new EptGoodsExpandVo();
        List<EptGoodsExpandVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
