package com.vanvov.modules.goods.field.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.mapper.EptGoodsFieldMapper;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 商品字段业务层处理
 * @date 2022-12-23
 */
@Service
public class EptGoodsFieldServiceImpl extends ServiceImpl<EptGoodsFieldMapper, EptGoodsField> implements IEptGoodsFieldService {
    /**
     * 商品字段 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptGoodsFieldVo> mListPage(EptGoodsFieldVo vo) {
        IPage<EptGoodsFieldVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsFieldVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsFieldVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptGoodsFieldVo> mList(EptGoodsFieldVo vo) {
        if (vo == null) new EptGoodsFieldVo();
        List<EptGoodsFieldVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 查询字段
     *
     * @param deptId 门店ID
     */
    @Override
    public List<EptGoodsField> fieldsList(Long deptId, String del) {
        List<EptGoodsField> fields = lambdaQuery().eq(EptGoodsField::getStatus, "0").eq(del != null, EptGoodsField::getIsDel, del).and(wr -> wr.eq(EptGoodsField::getDeptId, deptId).or().isNull(EptGoodsField::getDeptId)).list();
        return fields.stream().filter(t -> StringUtils.isNotBlank(t.getFieldName())).filter(t -> StringUtils.isNotBlank(t.getFieldCode())).collect(Collectors.toList());
    }

    /**
     * @param deptId 门店ID
     */
    @Override
    public String genFieldCode(Long deptId) {
        String code;
        boolean make;
        do {
            code = RandomStringUtils.randomAlphabetic(5);
            make = lambdaQuery().eq(EptGoodsField::getDeptId, deptId).eq(EptGoodsField::getFieldCode, code).count() > 0;
        } while (make);

        return code;
    }
}
