package com.vanvov.modules.goods.goods.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 商品信息对象 ept_goods
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_goods")
public class EptGoods implements Serializable {

private static final long serialVersionUID=1L;


    /** 商品Id */
    @TableId(value = "goods_id")
    private Long goodsId;

    /** 商品名称 */
    private String goodsName;

    /** 条形码 */
    private String barCode;

    /** 计价单位 */
    private String salesUnit;

    /** 零售价 */
    private BigDecimal retailPrice;

    /** 会员价 */
    private BigDecimal memberPrice;

    /** 促销价 */
    private BigDecimal salePrice;

    /** 二维码URL */
    private String qrcodeUrl;

    /** 刷新次数 */
    private Long refreshTimes;

    /** 商品图片(（base64）多张用分号隔开) */
    private String goodsPhoto;

    /** 删除标志（0代表存在 2代表删除） */
//    @TableLogic
    private String delFlag;
    
    /** 创建者 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新者 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
