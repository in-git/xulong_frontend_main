package com.vanvov.modules.priceTag.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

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
    private Long tagResolution; //String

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

    /**
     * 价签图片地址（By zsj on Sep 28，2022 Wed 10:17）
     */
    @TableField(value = "imgSrc", fill = FieldFill.INSERT_UPDATE) //通常情况下，默认的映射规则会导致：Unknown column 'img_src' in 'field list'
    private String imgSrc;

    /**
     * 剩余电量（By zsj on Sep 28，2022 Wed 10:18）
     */
    @TableField(numericScale = "2")
    private float soc;

    /**
     * 摄氏温度（By zsj on Sep 28，2022 Wed 10:26）
     */
    @TableField(numericScale = "2")
    private float centigrade;

    /**
     * 基站Id（By zsj on Nov 09，2022 Wed 9:24）
     */
    private Long stationId;

    /**
     * 价签刷新次数（By zsj on Nov 11，2022 Fri 11:35）
     */
    private Long refreshTimes;

    /**
     * 所在基站连接此价签的信号强度（取值：0-100）[By zsj on Nov 16，2022 Wed 11:24]
     */
    private Byte rssi;

    /**
     * 价签固件的当前版本（更新自价签心跳包）[By zsj on Nov 17，2022 Thu 15:43]
     */
    private String currentFwcode;

    /**
     * 上次请求升级到的固件版本（By zsj on Nov 17，2022 Thu 15:44）
     */
    private String requestedFwcode;

    /**
     * 固件升级的结果（0：成功；1：失败）[By zsj on Nov 17，2022 Thu 15:45]
     */
    private Integer upgradeResult;
}
