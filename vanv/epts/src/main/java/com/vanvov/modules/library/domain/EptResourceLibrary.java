package com.vanvov.modules.library.domain;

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
 * 素材库对象 ept_resource_library
 *
 * @author vanv
 * @date 2024-03-01
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_resource_library")
public class EptResourceLibrary implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "res_id")
    private Long resId;

    /**
     * 名称
     */
    private String name;

    /**
     * 类型（0图片 1视频 2字体 3文档 4归档 5其他）
     */
    private String type;

    /**
     * 语种支持（eg:zh、en...）
     */
    private String lang;

    /**
     * 索引标签
     */
    private String word;

    /**
     * URL
     */
    private String uri;

    /**
     * 封面
     */
    private String cover;

    /**
     * MD5
     */
    private String md5;

    /**
     * 格式
     */
    private String format;

    /**
     * 字节大小
     */
    private Long bytes;

    /**
     * 类型（0私有 1共享）
     */
    private String share;

    /**
     * 模式(0 LCD 1 ESL)
     */
    private String mode;

    /**
     * 状态（0生效 1审核中 2驳回）
     */
    private String status;

    /**
     * 门店ID
     */
    private Long deptId;

    /**
     * 素材尺寸（eg:296*128）
     */
    private Long sizeId;

    /**
     * 原因
     */
    private String reason;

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
