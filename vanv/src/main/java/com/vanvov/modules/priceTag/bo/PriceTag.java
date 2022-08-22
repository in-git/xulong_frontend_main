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

    private String tagCode;

    private String mac;

    private String rssi;
}
