package com.vanvov.modules.device.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * LCD设备对象 ept_media_device
 *
 * @author vanv
 * @date 2024-03-01
 */
@Data
@NoArgsConstructor
@TableName(value = "ept_media_device", autoResultMap = true)
public class EptMediaDevice implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 设备编码
     */
    @TableId(value = "media_id")
    private String mediaId;

    /**
     * MAC地址
     */
    private String mac;

    /**
     * 状态（0在线 1离线）
     */
    private String status;

    /**
     * 位置
     */
    private String location;

    /**
     * URL
     */
    private String uri;

    /**
     * 多商品绑定
     */
    @TableField(value = "`ref`", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray ref;

    /**
     * 标签
     */
    @ExcelIgnore
    private String label;

    /**
     * 刷新次数
     */
    private Integer refreshTimes;

    /**
     * 最近更新时间
     */
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    private Date lastOnlineTime;

    /**
     * 模板Id
     */
    private Long templateId;

    /**
     * 响应报文
     */
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray resp;

    /**
     * 广告
     */
    private String publish;

    /**
     * 空闲
     */
    private String idle;

    /**
     * 尺寸
     */
    private Long resolutionId;

    /**
     * 门店ID
     */
    private Long deptId;

    /**
     * 已刷新版本
     */
    private Integer nLast;

    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 升级版本
     */
    private String fwTarget;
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
