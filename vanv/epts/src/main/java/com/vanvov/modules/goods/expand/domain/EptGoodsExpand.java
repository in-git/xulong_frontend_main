package com.vanvov.modules.goods.expand.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商品扩展属性对象 ept_goods_expand
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName("ept_goods_expand")
public class EptGoodsExpand implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "expand_id")
    private Long expandId;

    /**
     * 商品Id
     */
    private Long goodsId;

    /**
     * 商品字段Id
     */
    private Long fieldId;

    /**
     * 扩展字段值
     */
    private String value;

}
