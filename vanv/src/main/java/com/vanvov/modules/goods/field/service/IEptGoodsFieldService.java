package com.vanvov.modules.goods.field.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;

import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 商品字段业务层接口
 * @date 2022-12-23
 */
public interface IEptGoodsFieldService extends ICommonService<EptGoodsField, EptGoodsFieldVo> {
    /**
     * 查询字段
     *
     * @param deptId 门店ID
     * @param del    Y/N
     */
    List<EptGoodsField> fieldsList(Long deptId, String del);

    /**
     * 生成字段编码
     *
     * @param deptId 门店ID
     */
    String genFieldCode(Long deptId);
}
