package com.vanvov.modules.store.domain;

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
 * 门店对象 ept_store
 *
 * @author vanv
 * @date 2022-12-29
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_store")
public class EptStore implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 门店ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 总店ID
     */
    private Long parentId;

    /**
     * 门店名称
     */
    private String storeName;

    /**
     * 门店管理者
     */
    private String storeManager;

    /**
     * 门店编号
     */
    private String storeNo;

    /**
     * 联系电话
     */
    private String telephone;

    /**
     * 状态（0正常 1过期）
     */
    private String status;

    /**
     * 续费日期
     */
    private Date renew;

    /**
     * 到期日期
     */
    private Date expire;

    /**
     * 自定义参数
     */
    private String details;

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