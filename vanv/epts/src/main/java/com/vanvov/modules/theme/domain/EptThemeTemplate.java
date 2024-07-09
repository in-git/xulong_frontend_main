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
 * 主题模板对象 ept_theme_template
 *
 * @author vanv
 * @date 2024-05-30
 */
@Data
@Accessors
@NoArgsConstructor
@TableName(value = "ept_theme_template", autoResultMap = true)
public class EptThemeTemplate implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "theme_id")
    private Long themeId;

    /**
     * 模板名称
     */
    private String themeName;

    /**
     * 缩放比例
     */
    private Float scale;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 背景链接
     */
    private String background;

    /**
     * 边框
     */
    private String texture;

    /**
     * 视频
     */
    private String imageSrc;

    /**
     * 图片
     */
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private JSONArray image;

    /**
     * 门店ID
     */
    private Long deptId;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}