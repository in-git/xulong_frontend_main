package com.vanvov.modules.saas.domain;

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
 * saas平台信息对象 ept_saas
 *
 * @author vanv
 * @date 2023-04-06
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_saas")
public class EptSaas implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * SID
     */
    @TableId(value = "sid")
    private String sid;

    /**
     * 密钥
     */
    private String encrypt;

    /**
     * 名称
     */
    private String platform;

    /**
     * 状态 (0启用 1停用)
     */
    private String status;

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