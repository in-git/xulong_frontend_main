package com.vanvov.modules.firmware.domain;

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
 * 固件版本对象 ept_firmware
 *
 * @author vanv
 * @date 2023-02-06
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_firmware")
public class EptFirmware implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 尺寸ID
     */
    private Long resolutionId;

    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 文件路径
     */
    private String fwFile;

    /**
     * 文件MD5
     */
    private String fwMd5;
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
