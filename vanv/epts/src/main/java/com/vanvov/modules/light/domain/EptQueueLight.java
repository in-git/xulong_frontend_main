package com.vanvov.modules.light.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vanvov.common.enums.QueueStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 闪灯记录对象 ept_queue_light
 *
 * @author vanv
 * @date 2024-03-01
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_queue_light")
public class EptQueueLight implements Serializable {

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
     * 闪灯次数
     */
    private Integer lightTimes;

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
     * 刷新状态(1指令待发送 2指令发送中 3指令已完成 4指令已超时)
     */
    private QueueStatus status;

    /**
     * 门店ID
     */
    private Long deptId;

}
