package com.vanvov.modules.store.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
    import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: store视图对象
 */
@Data
@ApiModel("store视图对象")
public class EptStoreVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @ApiModelProperty("ID")
    private Long id;

                                    /** 门店名称 */
                                                            @Excel(name = "门店名称")
                    @ApiModelProperty("门店名称")
        private String storeName;
                                /** 登陆地址 */
                                                            @Excel(name = "登陆地址")
                    @ApiModelProperty("登陆地址")
        private String storeUrl;
                                /** 门店账号 */
                                                            @Excel(name = "门店账号")
                    @ApiModelProperty("门店账号")
        private String storeAccount;
                                /** 门店密码 */
                                                            @Excel(name = "门店密码")
                    @ApiModelProperty("门店密码")
        private String storePassword;
                                /** 门店管理者 */
                                                            @Excel(name = "门店管理者")
                    @ApiModelProperty("门店管理者")
        private String storeManager;
                                /** 联系电话 */
                                                            @Excel(name = "联系电话")
                    @ApiModelProperty("联系电话")
        private String storePhone;
                                /** 门店设备数 */
                                                            @Excel(name = "门店设备数")
                    @ApiModelProperty("门店设备数")
        private String storeEquipmentCount;
            
}
