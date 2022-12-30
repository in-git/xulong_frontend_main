package com.vanvov.modules.v2.common.utils;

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
 * @description: 商品处理
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class GoodsUtils {

    private List<String> strings;

    private Map<String, Long> fields;

    private final IEptGoodsFieldService goodsFieldService;

    private final IEptGoodsExpandService eptGoodsExpandService;


    /**
     * 商品本体属性
     */
    private List<String> goodsFields() {
        if (strings == null || strings.isEmpty()) {
            strings = Arrays.stream(ReflectUtil.getFields(EptGoods.class)).map(Field::getName).collect(Collectors.toList());
        }
        return strings;
    }

    /**
     * 商品本体属性与扩展属性
     */
    private Map<String, Long> goodsExpandFields() {
        if (fields == null || fields.isEmpty()) {
            fields = goodsFieldService.list().stream().filter(t -> StringUtils.isNotBlank(t.getFieldCode())).collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
        }
        return fields;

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
        List<String> strings = goodsFields();
        List<EptGoodsExpand> expands = eptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
        Map<Long, String> mExpands = expands.stream().filter(t -> t.getFieldId() != null && StringUtils.isNotBlank(t.getValue())).collect(Collectors.toMap(EptGoodsExpand::getFieldId, EptGoodsExpand::getValue, (v1, v2) -> v1));
        // 存储字段与值
        Map<String, Object> obj = new HashMap<>();

        for (Map.Entry<String, Long> entry : goodsExpandFields().entrySet()) {
            String t = entry.getKey();
            if (strings.contains(t)) {
                // 方法名
                String method = String.format("get%s%s", t.toUpperCase().charAt(0), t.substring(1));
                // 赋值
                obj.put(t, ReflectUtil.invoke(goods, method));
                continue;
            }
            if (mExpands.containsKey(entry.getValue())) {
                obj.put(t, mExpands.get(entry.getValue()));
            }
        }
        return obj;
    }
}
