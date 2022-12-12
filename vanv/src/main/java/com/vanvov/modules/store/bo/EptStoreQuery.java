package com.vanvov.modules.store.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * store分页查询对象 ept_store
 *
 * @author vanvov
 * @date 2022-12-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("store分页查询对象")
public class EptStoreQuery extends BaseEntity {

                                    /** 门店名称 */
                    @ApiModelProperty("门店名称")
        private String storeName;
                                /** 登陆地址 */
                    @ApiModelProperty("登陆地址")
        private String storeUrl;
                                /** 门店账号 */
                    @ApiModelProperty("门店账号")
        private String storeAccount;
                                /** 门店密码 */
                    @ApiModelProperty("门店密码")
        private String storePassword;
                                /** 门店管理者 */
                    @ApiModelProperty("门店管理者")
        private String storeManager;
                                /** 联系电话 */
                    @ApiModelProperty("联系电话")
        private String storePhone;
                                /** 门店设备数 */
                    @ApiModelProperty("门店设备数")
        private String storeEquipmentCount;
            
}