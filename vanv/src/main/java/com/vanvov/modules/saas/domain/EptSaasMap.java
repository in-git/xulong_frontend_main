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
 * 平台注册信息对象 ept_saas_map
 *
 * @author vanv
 * @date 2023-04-06
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_saas_map")
public class EptSaasMap implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 商户UID
     */
    @TableId(value = "uid")
    private String uid;

    /**
     * 总商户UID
     */
    private String parentUid;

    /**
     * 平台标识
     */
    private String platform;

    /**
     * 自定义参数
     */
    private String extendParams;

    /**
     * 账号ID
     */
    private Long userId;

    /**
     * 下次通知时间
     */
    private Integer retryTm;

    /**
     * 激活回调
     */
    private String notice;

    /**
     * SID
     */
    private String sid;

    /**
     * 状态 (0已注册 1审核中 2已注销)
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
