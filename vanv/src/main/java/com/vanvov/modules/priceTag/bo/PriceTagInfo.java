package com.vanvov.modules.priceTag.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 价签信息
 * @author: Mao
 * @create: 2021-10-09 17:13
 */
@Data
public class PriceTagInfo implements Serializable {
    private static final long serialVersionUID = -1706035208826795552L;

    /** 基站编号 */
    private String stationNum;

    /** 信号范围内价签 */
    private Integer rangeTag;

    private List<PriceTag> tags;
}
