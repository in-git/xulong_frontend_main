package com.vanvov.modules.v2.common.utils;

import cn.hutool.core.util.ReflectUtil;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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
 * @description: 商品处理
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class GoodsUtils {

    private List<String> strings;

    private final IEptGoodsFieldService goodsFieldService;

    /**
     * @return 商品基本属性
     */
    private List<String> goodsFields() {
        if (strings == null || strings.isEmpty()) {
            strings = Arrays.stream(ReflectUtil.getFields(EptGoods.class)).map(Field::getName).collect(Collectors.toList());
        }
        return strings;
    }

    /**
     * @return 商品扩展属性的字段名与名称
     */
    private Map<String, Long> expandFieldCode() {

        List<EptGoodsField> fields = goodsFieldService.list();

        return fields.stream().filter(t -> StringUtils.isNotEmpty(t.getFieldCode()) && StringUtils.isNotEmpty(t.getFieldName())).collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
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

        Map<String, Long> name2fileId = expandFieldCode();

        goodsFields().stream().filter(name2fileId::containsKey).forEach(t -> {
            // 方法名
            String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
            // 赋值
            obj.put(t, ReflectUtil.invoke(goods, method));
        });
        return obj;
    }

}
