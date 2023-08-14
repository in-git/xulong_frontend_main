package com.vanvov.modules.jobs.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Date;

/**
 * 计划任务对象 ept_jobs
 *
 * @author vanv
 * @date 2023-05-23
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_jobs")
public class EptJobs implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 计划名称
     */
    private String name;

    /**
     * 计划类型(0单次 1每天 2自定义日期 3星期)
     */
    private String type;

    /**
     * 开始时间
     */
    private LocalTime start;

    /**
     * 结束时间
     */
    private LocalTime stop;

    /**
     * 自定义参数
     */
    private String details;

    /**
     * 时区
     */
    private String zoneTime;

    /**
     * 执行状态（0:待执行 1:已执行 2:已终止 3:已过期 4:已丢弃）
     */
    private String execState;

    /**
     * 状态(0启用 1停用)
     */
    private String status;

    /**
     * 门店ID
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
