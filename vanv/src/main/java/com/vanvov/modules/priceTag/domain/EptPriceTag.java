package com.vanvov.modules.priceTag.domain;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 价签管理对象 ept_price_tag
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_price_tag")
public class EptPriceTag implements Serializable {

private static final long serialVersionUID=1L;


    /** 价签Id */
    @TableId(value = "tag_id")
    private Long tagId;

    /** 价签code */
    private String tagCode;

    /** 商品Id */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long goodsId;
    
    /** 模板Id */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long templateId;

    /** MAC地址 */
    private String mac;

    /** 价签分辨率 */
    private String tagResolution;

    /** 价签颜色 */
    private String tagColor;

    /** 价签型号 */
    private String tagModel;

    /** 绑定时间 */
    private Date bindingTime;

    /** 最近更新时间 */
    private Date lastUpdateTime;

    /** 最近在线时间 */
    private Date lastOnlineTime;

    /** 价签状态（0在线 1离线） */
    private String status;
    
    /**价签图片（base64）*/
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String tagPhoto;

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

    /** 备注 */
    private String remark;

}
