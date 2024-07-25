package com.vanvov.modules.publicize.domain;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 广告投放对象 ept_publicize
 *
 * @author vanv
 * @date 2024-05-17
 */
@Data
@NoArgsConstructor
@TableName(value = "ept_publicize", autoResultMap = true)
public class EptPublicize implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 广告名称
     */
    private String name;

    /**
     * 广告尺寸
     */
    private String publicizeSize;

    /**
     * 投放素材
     */
    @TableField(value = "`materials`", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray materials;

    /**
     * 内容大小
     */
    private Long materialsBytes;

    /**
     * 目标类型(0选择设备 1全部设备 2分组设备)
     */
    private String type;

    /**
     * 时区
     */
    private String timeZone;

    /**
     * 触发类型(0单次 1每天 2自定义日期 3星期)
     */
    private String timeType;

    /**
     * 星期
     */
    private String week;

    /**
     * 投放对象
     */
    @TableField(value = "`objects`", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray objects;

    /**
     * 投放时间
     */
    @TableField(value = "`publish_time`", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray publishTime;

    /**
     * 投放状态
     */
    private String publishStatus;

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
