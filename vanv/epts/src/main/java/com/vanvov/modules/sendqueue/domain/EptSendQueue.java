package com.vanvov.modules.sendqueue.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 下发队列对象 ept_send_queue
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName("ept_send_queue")
public class EptSendQueue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "queue_id")
    private Long queueId;

    /**
     * 价签code
     */
    private String tagCode;

    /**
     * 商品ID
     */
    private Long goodsId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 条形码
     */
    private String barCode;

    /**
     * 零售价
     */
    private BigDecimal retailPrice;

    /**
     * 基站编号
     */
    private String stationNum;

    /**
     * 下发时间
     */
    private Date sendTime;

    /**
     * 次数
     */
    private Integer times;

    /**
     * 下发批次
     */
    private String batchName;

    /**
     * 队列类型（0推送 1拉取 2升级 3闪灯）
     */
    private String type;

    /**
     * 完成时间
     */
    private Date doneTime;

    /**
     * 任务标识
     */
    private Integer packetSn;

    /**
     * 刷新状态(1待更新 2更新中 3已更新 4已过期)
     */
    private QueueStatus status;

    /**
     * 触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    private TriggerType triggerType;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 价签尺寸
     */
    private Long resolutionId;

    /**
     * 门店
     */
    private Long deptId;

    /**
     * 错误原因
     */
    private QueueError err;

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