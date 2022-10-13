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
 * 模板管理对象 ept_template
 *
 * @author vanv
 * @date 2022-03-11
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
     * 模板Code
     */
    private String templateCode;

    /**
     * 编号
     */
    private Integer autoNum;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 价签分辨率
     */
    private Long templateResolution; //String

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

    /**
     * 缩放比例（By zsj on Sep 23，2022 Fri 16:53）
     */
    private String scale;

    /**
     * 模板图片地址（By zsj on Sep 28，2022 Wed 9:55）
     */
    @TableField(value = "imgSrc", fill = FieldFill.INSERT_UPDATE)
    private String imgSrc;
}
