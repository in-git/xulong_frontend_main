package com.vanvov.modules.v2.common.utils;

import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.AllArgsConstructor;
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


    private final IEptGoodsExpandService goodsExpandService;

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
    private Map<String, String> expandFieldCode() {

        List<EptGoodsField> fields = goodsFieldService.list();

        return fields.stream().filter(t -> StringUtils.isNotEmpty(t.getFieldCode()) && StringUtils.isNotEmpty(t.getFieldName()))
                .collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldName, (v1, v2) -> v1));
    }


    /**
     * @return 商品扩展属性的字段名与名称
     */
    private Map<Long, String> expandFieldId() {

        List<EptGoodsField> fields = goodsFieldService.list();

        return fields.stream().filter(t -> (t.getFieldId() != null) && StringUtils.isNotEmpty(t.getFieldName()))
                .collect(Collectors.toMap(EptGoodsField::getFieldId, EptGoodsField::getFieldName, (v1, v2) -> v1));
    }

    /**
     * @param goods 商品信息
     * @return 商品所有属性与值
     */
    public Map<String, Object> goodsInformation(EptGoods goods) {
        if (goods == null) {
            log.error("传入的商品数据为空");
            return new HashMap<>();
        }
        // 存储字段与值
        Map<String, Object> obj = new HashMap<>();

        Map<String, String> code = expandFieldCode();

        goodsFields().stream().filter(code::containsKey).forEach(t -> {
            // 方法名
            String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
            // 赋值
            obj.put(code.get(t), ReflectUtil.invoke(goods, method));
        });

        List<EptGoodsExpand> expands = goodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));

        if (expands != null) {
            Map<Long, String> map = expandFieldId();
            expands.stream().filter(t -> map.containsKey(t.getFieldId())).forEach(t -> obj.put(map.get(t.getFieldId()), t.getValue()));
        }
        return obj;
    }

}
