package com.vanvov.modules.station.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 基站对象 ept_station
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName("ept_station")
public class EptStation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "station_id")
    private Long stationId;

    /**
     * 基站编号
     */
    private String stationNum;

    /**
     * 基站名称
     */
    private String stationName;

    /**
     * 基站IP
     */
    private String stationIp;

    /**
     * MAC地址
     */
    private String mac;

    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 状态（0在线 1离线）
     */
    private String status;

    /**
     * 门店
     */
    private Long deptId;

    /**
     * 信号范围内价签
     */
    private Integer rangeTag;

    /**
     * 组网编号
     */
    private Byte belongSn;
    /**
     * 下发次数
     */
    private Integer sendTimes;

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