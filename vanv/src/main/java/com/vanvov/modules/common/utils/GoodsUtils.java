package com.vanvov.modules.common.utils;

import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/1 12:29:01
 * @description: 商品字段处理
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class GoodsUtils {
    private List<String> strings;

    private final Map<Long, Map<String, Long>> mFields = new HashMap<>();

    private final IEptGoodsFieldService goodsFieldService;

    private final IEptGoodsExpandService eptGoodsExpandService;

    /**
     * 商品默认属性
     */
    public List<String> goodsFields() {
        if (strings == null || strings.isEmpty()) {
            synchronized (GoodsUtils.class) {
                if (strings == null || strings.isEmpty()) {
                    strings = Arrays.stream(EptGoods.class.getDeclaredFields()).map(Field::getName).filter(t -> !"serialVersionUID".equalsIgnoreCase(t)).collect(Collectors.toList());
                }
            }
        }
        return strings;
    }

    /**
     * 商品动态属性
     *
     * @param id 门店ID
     */
    public Map<String, Long> goodsExpandFields(Long id) {
        Map<String, Long> fields = mFields.get(id);
        if (fields == null) {
            fields = goodsFieldService.list(new LambdaQueryWrapper<EptGoodsField>().select(EptGoodsField::getFieldId, EptGoodsField::getFieldCode, EptGoodsField::getFieldName).eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0").eq(EptGoodsField::getDeptId, id).or().isNull(EptGoodsField::getDeptId)).stream().filter(t -> StringUtils.isNotBlank(t.getFieldCode())).collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
            mFields.put(id, fields);
        }
        return fields;
    }

    /**
     * 修改了商品字段,置空商品扩展属性
     *
     * @param id 门店ID
     */
    public void upgradeFields(Long id) {
        mFields.put(id, null);
    }

    /**
     * @param goods 商品信息
     * @return 商品所有属性与值
     */
    public Map<String, Object> goodsExpands(EptGoods goods) {
        if (goods == null) {
            log.error("传入的商品数据为空");
            return new HashMap<>();
        }
        // 存储字段与值
        Map<String, Object> obj = new HashMap<>();
        // 商品基本字段
        List<String> strings = goodsFields();
        for (String t : strings) {
            // 方法名
            String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
            // 赋值
            obj.put(t, ReflectUtil.invoke(goods, method));
        }
        // 商品的扩展属性
        List<EptGoodsExpand> expands = eptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
        Map<Long, String> mExpands = expands.stream().filter(t -> t.getFieldId() != null).collect(Collectors.toMap(EptGoodsExpand::getFieldId, t -> StringUtils.isBlank(t.getValue()) ? " " : t.getValue(), (v1, v2) -> v1));
        for (Map.Entry<String, Long> entry : goodsExpandFields(goods.getDeptId()).entrySet()) {
            String t = entry.getKey();
            if (mExpands.containsKey(entry.getValue())) {
                obj.put(t, mExpands.get(entry.getValue()));
            }
        }
        return obj;
    }
}
