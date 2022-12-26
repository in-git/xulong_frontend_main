package com.vanvov.modules.template.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
@Accessors(chain = true)
@TableName("ept_template")
public class EptTemplate implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "template_id")
    private Long templateId;

    /**
     * 模板代码
     */
    private String templateCode;

    /**
     * 自动编号
     */
    private Integer autoNum;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 价签分辨率
     */
    private Long templateResolution;

    /**
     * 价签颜色
     */
    private String templateColor;

    /**
     * 模板状态（0：未绘制，1：已绘制）
     */
    private String templateStatus;

    /**
     * 模板绘制数据
     */
    private String templateData;

    /**
     * 模板预览图(base64)
     */
    private String preview;

    /**
     * 缩放比例
     */
    private Float scale;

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
