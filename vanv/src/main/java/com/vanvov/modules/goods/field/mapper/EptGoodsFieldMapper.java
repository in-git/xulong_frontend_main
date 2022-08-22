package com.vanvov.modules.goods.field.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldQueryBo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import org.apache.ibatis.annotations.Param;

/**
 * 商品字段Mapper接口
 *
 * @author vanv
 * @date 2021-10-09
 */
public interface EptGoodsFieldMapper extends BaseMapperPlus<EptGoodsField> {

    Page<EptGoodsFieldVo> listPage(Page<EptGoodsFieldVo> page, @Param(Constants.QB) EptGoodsFieldQueryBo bo);

}
