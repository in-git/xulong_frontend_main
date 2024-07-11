package com.vanvov.modules.theme.domain;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 主题组件对象 ept_theme_component
 *
 * @author vanv
 * @date 2024-05-30
 */
@Data
@Accessors
@NoArgsConstructor
@TableName(value = "ept_theme_component", autoResultMap = true)
public class EptThemeComponent implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "component_id")
    private Long componentId;

    /**
     * 组件名称
     */
    private String componentName;

    /**
     * 组件内容
     */
    private String components;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 缩放比例
     */
    private Float scale;

    /**
     * 组件(URL)
     */
    private String imgSrc;

    /**
     * 标识（0主体 1关联）
     */
    private String major;

    /**
     * 关联模版
     */
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray ref;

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
