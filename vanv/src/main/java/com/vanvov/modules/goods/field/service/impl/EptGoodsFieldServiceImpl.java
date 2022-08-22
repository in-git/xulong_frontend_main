package com.vanvov.modules.goods.field.service.impl;

    import com.baomidou.mybatisplus.core.conditions.Wrapper;
    import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
    import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
    import com.vanvov.common.utils.PageUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.core.page.TableDataInfo;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldQueryBo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.mapper.EptGoodsFieldMapper;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;

import java.util.List;

/**
 * 商品字段Service业务层处理
 *
 * @author vanv
 * @date 2021-10-09
 */
@Service
public class EptGoodsFieldServiceImpl extends ServiceImpl<EptGoodsFieldMapper, EptGoodsField> implements IEptGoodsFieldService {

    @Override
    public TableDataInfo<EptGoodsFieldVo> queryPageList(EptGoodsFieldQueryBo bo) {
        Page<EptGoodsFieldVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptGoodsFieldVo> queryList(EptGoodsFieldQueryBo bo) {
        Page<EptGoodsFieldVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public boolean verifyFieldCode(Long fieldId, String fieldCode) {
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoodsField::getFieldCode, fieldCode);
        wrapper.ne((fieldId != null && fieldId > 0), EptGoodsField::getFieldId, fieldId);
        Integer count = baseMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public List<EptGoodsField> findGoodsExpandFields() {
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoodsField::getIsDel, "Y");
        wrapper.eq(EptGoodsField::getStatus, "0");
        return baseMapper.selectList(wrapper);
    }

}
