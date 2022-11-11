package com.vanvov.modules.sendqueue.bo;

import lombok.Data;

/**
 * @description: 基站收到下发数据作出应答
 * @author: zsj
 * @create: 2022-11-09 16:23
 */

@Data
public class StationReceived {
    private String queueId;
    private String stationNum;
    private Integer packetSN; //包流号
}
