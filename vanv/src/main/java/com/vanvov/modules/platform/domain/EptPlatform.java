package com.vanvov.modules.platform.domain;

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
 * 平台注册信息对象 ept_platform
 *
 * @author vanv
 * @date 2023-04-04
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_platform")
public class EptPlatform implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 商户UID
     */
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

    @TableField(value = "params")
    private String extendParams;

    /**
     * 状态 (0已注册 1审核中 2已注销)
     */
    private String status;

    /**
     * 账号ID
     */
    private Long userId;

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
