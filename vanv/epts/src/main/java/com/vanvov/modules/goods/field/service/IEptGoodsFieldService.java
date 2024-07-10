package com.vanvov.modules.goods.field.service;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;

import java.util.List;
import java.util.function.BiFunction;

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

    /**
     * 自定义字段批量操作
     *
     * @param deptId      门店ID
     * @param jsonObjects 字段
     */
    <T> T goodsFieldList(Long deptId, List<JSONObject> jsonObjects, BiFunction<StringBuilder, List<KvObject<String, String>>, T> func);
}
