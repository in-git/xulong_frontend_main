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
    @TableId(value = "firmware_id")
    private Long firmwareId;

    /**
     * 固件名称
     */
    private String fileName;

    /**
     * 固件版本
     */
    private String fwVersion;

    /**
     * 尺寸ID
     */
    private Long resolutionId;

    /**
     * 门店ID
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

}
