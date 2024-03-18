package com.vanvov.modules.app.domain;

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
 * APP版本信息对象 ept_app_version
 *
 * @author vanv
 * @date 2024-03-25
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_app_version")
public class EptAppVersion implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * A版本名称
     */
    @TableId(value = "version_name")
    private String versionName;

    /**
     * A版本号
     */
    private Long number;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 链接地址
     */
    private String fileUri;

    /**
     * 平台类型(0 Android 1 IOS)
     */
    private String platform;

    /**
     * 强制更新 (Y是 N否)
     */
    private String force;

    /**
     * 更新明细
     */
    private String note;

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
