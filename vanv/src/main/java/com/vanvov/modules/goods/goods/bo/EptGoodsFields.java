package com.vanvov.modules.goods.goods.bo;

import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate:2022/11/24 17:55
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EptGoodsFields extends EptGoods {
    private Map<String, String> fields;

}
