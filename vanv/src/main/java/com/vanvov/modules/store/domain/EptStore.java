package com.vanvov.modules.store.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @authoer: vanvov
 * @createDate: ${DATE} ${TIME}
 * @description: store对象 ept_store
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_store")
public class EptStore implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 门店名称
     */
    private String storeName;

    /**
     * 登陆地址
     */
    private String storeUrl;

    /**
     * 门店账号
     */
    private String storeAccount;

    /**
     * 门店密码
     */
    private String storePassword;

    /**
     * 门店管理者
     */
    private String storeManager;

    /**
     * 联系电话
     */
    private String storePhone;

    /**
     * 门店设备数
     */
    private String storeEquipmentCount;

}
