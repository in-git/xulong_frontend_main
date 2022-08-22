package com.vanvov.modules.sendqueue.bo;

import lombok.Data;

/**
 * @description: 更新价签通知
 * @author: Mao
 * @create: 2021-10-12 14:31
 */
@Data
public class PriceTagUpdated {

    private String queueId;

    private String stationNum;
}
