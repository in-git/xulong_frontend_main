package com.vanvov.modules.priceTag.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/12/12
 */
@NoArgsConstructor
@Data
@TableName("ept_goods_ref")
public class EptGoodsRef implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 价签ID
     */
    private Long tagId;
    /**
     * 商品ID
     */
    private Long goodsRefId;

    /**
     * 别名
     */
    private String alias;
}
