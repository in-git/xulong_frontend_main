package com.vanvov.modules.goods.field.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 商品字段Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptGoodsFieldMapper extends BaseMapper<EptGoodsField> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptGoodsFieldVo> mListPage(IPage<EptGoodsFieldVo> page, @Param("ew") EptGoodsFieldVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsFieldVo> mListPage(@Param("ew") EptGoodsFieldVo vo);
}
