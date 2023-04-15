package com.vanvov.modules.priceTag.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.vanvov.common.serializer.BoolToStrDeserializer;
import com.vanvov.common.serializer.StrToBoolSerializer;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    @TableField("resolution_id")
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
     * 绑定模式(0自动 1手动)
     */
    @JsonSerialize(using = StrToBoolSerializer.class)
    @JsonDeserialize(using = BoolToStrDeserializer.class)
    private String bindMode;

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
     * 价签图片url
     */
    private String imgSrc;

    /**
     * 剩余电量
     */
    private BigDecimal soc;

    /**
     * 摄氏温度
     */
    private BigDecimal centigrade;

    /**
     * 功率
     */
    private BigDecimal power;

    /**
     * 速率
     */
    private BigDecimal rate;
    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 价签类型
     */
    private String type;

    /**
     * 最后刷新版本
     */
    private Integer vLast;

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
}
