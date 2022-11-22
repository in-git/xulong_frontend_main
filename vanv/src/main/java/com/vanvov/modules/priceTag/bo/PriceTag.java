package com.vanvov.modules.priceTag.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * @description: 价签
 * @author: Mao
 * @create: 2021-10-11 13:43
 */

@Data
public class PriceTag implements Serializable {
    private static final long serialVersionUID = 7930894017520799127L;

    private String tagCode;

    private String mac;

    private String rssi;

    private Integer packetSn; //By zsj on Nov 11, 2022 Fri 9:54

    private Integer flag; //标志位（By zsj on Nov 18, 2022 Fri 8:36）
    private String fwCode; //固件（版本）编码（... 8:37）
    private Integer soc;  //（剩余）电量（... 8:38）
    private Float centigrade;  //（摄氏）温度（... 8:39）
}
