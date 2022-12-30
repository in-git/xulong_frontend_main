package com.vanvov.modules.store.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 门店对象 ept_store
 *
 * @author vanv
 * @date 2022-12-27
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
     * 门店管理者
     */
    private String storeManager;

    /**
     * 联系电话
     */
    private String telephone;

    /**
     * 门店设备数
     */
    private Integer equipmentCount;

    /**
     * 关联账号
     */
    private Long userId;

}
