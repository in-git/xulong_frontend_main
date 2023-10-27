package com.vanvov.modules.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/1 12:29:01
 * @description: 商品字段处理
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class GoodsUtils {
    private volatile Set<Field> fields;
    private final Map<Long, Map<Long, String>> mFields = new HashMap<>();

    private final IEptGoodsFieldService goodsFieldService;

    private final IEptGoodsExpandService eptGoodsExpandService;

    private Map<Long, String> refExpandFields(Long id) {
        Map<Long, String> fields = mFields.get(id);
        if (fields == null) {
            LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().select(EptGoodsField::getFieldId, EptGoodsField::getFieldCode, EptGoodsField::getFieldName).eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0").eq(EptGoodsField::getDeptId, id);
            fields = goodsFieldService.list(wrapper).stream().filter(t -> StringUtils.isNotBlank(t.getFieldCode())).collect(Collectors.toMap(EptGoodsField::getFieldId, EptGoodsField::getFieldCode, (v1, v2) -> v1));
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
     * 获取商品所有内容
     */
    @SneakyThrows
    private Map<String, Object> refGoods(@NotNull EptGoods goods, @NotNull List<EptGoodsExpand> mExpands) {
        // 读取基础字段
        if (fields == null) {
            synchronized (GoodsUtils.class) {
                if (fields == null) {
                    // 忽略属性
                    Set<String> ignore = Stream.of(new String[]{"serialVersionUID", "createBy", "createTime", "updateBy", "updateTime"}).collect(Collectors.toSet());
                    fields = Arrays.stream(EptGoods.class.getDeclaredFields()).filter(t -> !ignore.contains(t.getName())).collect(Collectors.toSet());
                }
            }
        }
        Map<String, Object> obj = new HashMap<>();
        for (Field field : fields) {
            String name = field.getName();
            field.setAccessible(true);
            obj.put(name, field.get(goods));
        }
        // 映射自定义字段
        if (!mExpands.isEmpty()) {
            Map<Long, String> kv = refExpandFields(goods.getDeptId());
            for (EptGoodsExpand t : mExpands) {
                if (kv.containsKey(t.getExpandId())) {
                    obj.put(kv.get(t.getExpandId()), t.getValue());
                }
            }
        }
        return obj;
    }

    public Map<String, Object> refGoods(EptGoods goods) {
        if (goods == null) {
            log.warn("Product is null!");
            return new HashMap<>();
        }
        // 商品的扩展属性
        LambdaQueryWrapper<EptGoodsExpand> wrapper = new LambdaQueryWrapper<EptGoodsExpand>().select(EptGoodsExpand::getExpandId, EptGoodsExpand::getValue).eq(EptGoodsExpand::getGoodsId, goods.getGoodsId());
        return refGoods(goods, eptGoodsExpandService.list(wrapper));
    }
}