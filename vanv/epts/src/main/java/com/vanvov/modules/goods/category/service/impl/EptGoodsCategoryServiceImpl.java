package com.vanvov.modules.goods.category.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.modules.goods.category.domain.EptGoodsCategory;
import com.vanvov.modules.goods.category.mapper.EptGoodsCategoryMapper;
import com.vanvov.modules.goods.category.service.IEptGoodsCategoryService;
import com.vanvov.modules.goods.category.vo.EptGoodsCategoryVo;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 商品类别业务层处理
 * @date 2023-10-09
 */
@Service
public class EptGoodsCategoryServiceImpl extends ServiceImpl<EptGoodsCategoryMapper, EptGoodsCategory> implements IEptGoodsCategoryService {
    /**
     * 商品字段 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptGoodsCategoryVo> mListPage(EptGoodsCategoryVo vo) {
        IPage<EptGoodsCategoryVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsCategoryVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsCategoryVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptGoodsCategoryVo> mList(EptGoodsCategoryVo vo) {
        if (vo == null) new EptGoodsFieldVo();
        List<EptGoodsCategoryVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public void permission(LoginUser loginUser, Serializable id) {
        List<SFunction<EptGoodsCategory, ?>> params = new ArrayList<>();
        params.add(EptGoodsCategory::getDeptId);
        params.add(EptGoodsCategory::getCategoryName);
        iPermission(loginUser, id, EptGoodsCategory::getCategoryId, t -> new KvObject<>(t.getDeptId(), t.getCategoryName()), params);
    }

    @Override
    public void permissions(LoginUser loginUser, Serializable[] id) {
        List<SFunction<EptGoodsCategory, ?>> params = new ArrayList<>();
        params.add(EptGoodsCategory::getDeptId);
        params.add(EptGoodsCategory::getCategoryName);
        iPermissions(loginUser, id, EptGoodsCategory::getCategoryId, t -> new KvObject<>(t.getDeptId(), t.getCategoryName()), params);
    }
}
