package com.vanvov.modules.v2.param;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:15
 * @description:
 */

@Getter
@Setter
@ToString
public class ReqStationTag extends RequestParams {

    private String stationName;

    private String status;

    private String stationNum;

}
