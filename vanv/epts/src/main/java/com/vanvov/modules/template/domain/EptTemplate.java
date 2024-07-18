package com.vanvov.modules.template.domain;

import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 模版对象 ept_template
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName(value = "ept_template", autoResultMap = true)
public class EptTemplate implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "template_id")
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 价签分辨率
     */
    @TableField("resolution_id")
    private Long resolutionId;

    /**
     * 价签颜色
     */
    private String templateColor;

    /**
     * 模板绘制数据
     */
    private String templateData;

    /**
     * 模板图片地址
     */
    private String imgSrc;

    /**
     * 类型（0私有 1共享）
     */
    private String share;

    /**
     * 标识（0主体 1关联）
     */
    private String major;

    /**
     * 分屏标识（0单屏 1横向 2纵向）
     */
    private String split;

    /**
     * 分屏别名
     */
    private String alias;

    /**
     * 关联模版
     */
    @TableField(value = "`ref`",typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray ref;

    /**
     * 缩放比例
     */
    private Float scale;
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