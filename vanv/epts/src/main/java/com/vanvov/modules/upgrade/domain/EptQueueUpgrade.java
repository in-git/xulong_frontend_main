package com.vanvov.modules.upgrade.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vanvov.common.enums.QueueStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 升级记录对象 ept_queue_upgrade
 *
 * @author vanv
 * @date 2024-03-01
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_queue_upgrade")
public class EptQueueUpgrade implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "queue_id")
    private Long queueId;

    /**
     * 编码
     */
    private String tagCode;

    /**
     * 基站编号
     */
    private String stationNum;

    /**
     * 下发时间
     */
    private Date sendTime;

    /**
     * 完成时间
     */
    private Date doneTime;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 升级版本
     */
    private String fwTarget;

    /**
     * 刷新状态(1待升级 2升级中 3已升级 4已超时)
     */
    private QueueStatus status;

    /**
     * 用户名
     */
    private String username;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 门店ID
     */
    private Long deptId;

}
