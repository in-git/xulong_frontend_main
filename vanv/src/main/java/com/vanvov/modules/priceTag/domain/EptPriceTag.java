package com.vanvov.modules.priceTag.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 价签对象 ept_price_tag
 *
 * @author vanv
 * @date 2022-12-25
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_price_tag")
public class EptPriceTag implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 价签Id
     */
    @TableId(value = "tag_id")
    private Long tagId;

    /**
     * 价签code
     */
    private String tagCode;

    /**
     * 商品Id
     */
    private Long goodsId;

    /**
     * 模板Id
     */
    private Long templateId;

    /**
     * MAC地址
     */
    private String mac;

    /**
     * 价签分辨率
     */
    private Long tagResolution;

    /**
     * 所属基站/网关
     */
    private Long stationId;

    /**
     * 价签颜色
     */
    private String tagColor;

    /**
     * 价签型号
     */
    private String tagModel;

    /**
     * 绑定时间
     */
    private Date bindingTime;

    /**
     * 最近更新时间
     */
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    private Date lastOnlineTime;

    /**
     * 价签状态（0在线 1离线）
     */
    private String status;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 价签图片（base64）
     */
    private String tagPhoto;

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

    /**
     * 此基站连接该价签的信号强度值（0-100）
     */
    private Integer rssi;

    /**
     * 备注
     */
    private String remark;

    /**
     * 此价签刷新次数
     */
    private Integer refreshTimes;

    /**
     * 价签固件的当前版本（更新自价签心跳包）
     */
    private String currentFwcode;

    /**
     * 价签图片url
     */
    private String imgSrc;

    /**
     * 上次请求升级到的固件版本
     */
    private String requestedFwcode;

    /**
     * 剩余电量
     */
    private BigDecimal soc;

    /**
     * 固件升级的结果（0：成功；1：失败）
     */
    private Integer upgradeResult;

    /**
     * 摄氏温度
     */
    private BigDecimal centigrade;

}
