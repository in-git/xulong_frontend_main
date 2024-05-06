package com.vanvov.modules.queue.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * LCD下发记录对象 ept_media_queue
 *
 * @author vanv
 * @date 2024-03-01
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_media_queue")
public class EptMediaQueue implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "queue_id")
    private Long queueId;

    /**
     * 编码
     */
    private String mediaId;

    /**
     * 分辨率
     */
    private Long resolutionId;

    /**
     * 商品id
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
     * 会员价
     */
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    private BigDecimal salePrice;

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
     * 刷新状态(1待更新 2更新中 3已更新 4已超时)
     */
    private QueueStatus status;

    /**
     * 触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    private TriggerType triggerType;

    /**
     * 数据版本
     */
    private Integer nLast;

    /**
     * 门店ID
     */
    private Long deptId;

}