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
    private static final long serialVersionUID = -7725608042813959109L;

    private String tagCode;

    private String mac;

    private String rssi;

    private Integer packetSn; //By zsj on Nov 11, 2022 Fri 9:54
}
