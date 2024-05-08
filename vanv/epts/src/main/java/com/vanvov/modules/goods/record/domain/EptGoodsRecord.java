package com.vanvov.modules.goods.record.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 变价记录对象 ept_goods_record
 *
 * @author vanv
 * @date 2024-04-16
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_goods_record")
public class EptGoodsRecord implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "record_id")
    private Long recordId;

    /**
     * 商品ID
     */
    private Long goodsId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 来源标识
     */
    private String platform;

    /**
     * 原始数据
     */
    private String rawData;

    /**
     * 提交数据
     */
    private String postData;

    /**
     * 门店ID
     */
    private Long deptId;

    /**
     * 账号
     */
    private String username;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

}
