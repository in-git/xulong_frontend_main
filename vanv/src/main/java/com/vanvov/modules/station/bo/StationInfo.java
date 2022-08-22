package com.vanvov.modules.station.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 基站上报信息
 * @author: Mao
 * @create: 2021-10-09 11:44
 */
@Data
public class StationInfo implements Serializable {

    /** 基站编号 */
    private String stationNum;

    /** 基站IP */
    private String stationIp;

    /** MAC地址 */
    private String mac;

    private Date time;
}
