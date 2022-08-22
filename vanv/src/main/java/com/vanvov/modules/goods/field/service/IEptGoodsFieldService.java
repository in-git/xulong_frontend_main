package com.vanvov.modules.goods.field.service;

import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldQueryBo;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldAddBo;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * 商品字段Service接口
 *
 * @author vanv
 * @date 2021-10-09
 */
public interface IEptGoodsFieldService extends IServicePlus<EptGoodsField> {

    /**
     * 查询列表
     */
    TableDataInfo<EptGoodsFieldVo> queryPageList(EptGoodsFieldQueryBo bo);
    /**
     * 查询列表
     */
    List<EptGoodsFieldVo> queryList(EptGoodsFieldQueryBo bo);

    /**
     * 验证字段代码唯一
     * @param fieldId
     * @param fieldCode
     * @return
     */
    boolean verifyFieldCode(Long fieldId, String fieldCode);

    /**
     * 查询商品扩展字段
     * @return
     */
    List<EptGoodsField> findGoodsExpandFields();

}
