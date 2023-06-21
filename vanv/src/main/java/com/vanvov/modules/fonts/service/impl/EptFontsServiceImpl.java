package com.vanvov.modules.fonts.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.fonts.domain.EptFonts;
import com.vanvov.modules.fonts.mapper.EptFontsMapper;
import com.vanvov.modules.fonts.service.IEptFontsService;
import com.vanvov.modules.fonts.vo.EptFontsVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 字体业务层处理
 * @date 2023-05-23
 */
@Service
public class EptFontsServiceImpl extends ServiceImpl<EptFontsMapper, EptFonts> implements IEptFontsService {
    /**
     * 字体 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptFontsVo> mListPage(EptFontsVo vo) {
        IPage<EptFontsVo> page = new Page<>();
        if (vo == null) {
            vo = new EptFontsVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptFontsVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptFontsVo> mList(EptFontsVo vo) {
        if (vo == null) new EptFontsVo();
        List<EptFontsVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

}
