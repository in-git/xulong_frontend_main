package com.vanvov.modules.goods.goods.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品对象 ept_goods
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName("ept_goods")
public class EptGoods implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品Id
     */
    @TableId(value = "goods_id")
    private Long goodsId;

    /**
     * 商品sku
     */
    private String sku;
    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 条形码
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String barCode;

    /**
     * 零售价
     */
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal salePrice;

    /**
     * 计价单位
     */
    private String salesUnit;

    /**
     * 规格
     */
    private String specif;

    /**
     * 等级
     */
    private String grade;

    /**
     * 产地
     */
    private String origin;

    /**
     * 库存
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer stock;

    /**
     * 型号
     */
    private String model;

    /**
     * 货号
     */
    private String itemNo;

    /**
     * 促销开始
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String promotionBegin;

    /**
     * 促销结束
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String promotionEnd;

    /**
     * 生产日期
     */
    private String productionDate;

    /**
     * 仓库
     */
    private String warehouse;

    /**
     * 仓位
     */
    private String freightSpace;

    /**
     * 保质期
     */
    private String shelfLife;

    /**
     * 模式
     */
    private String mode;

    /**
     * 二维码URL
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String qrcodeUrl;

    /**
     * 刷新次数
     */
    private Long refreshTimes;

    /**
     * 商品图片
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String goodsPhoto;

    /**
     * 商品视频
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String goodsVideo;

    /**
     * 商品类别
     */
    private String category;

    /**
     * 部门
     */
    private String department;

    /**
     * 类型（0私有 1共享）
     */
    private String share;

    /**
     * 门店
     */
    private Long deptId;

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

    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
