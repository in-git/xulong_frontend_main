package com.vanvov.modules.station.vo;

import lombok.Data;

import java.util.List;

/**
 * @description: 折线图数据
 * @author: Mao
 * @create: 2021-10-09 09:48
 */
@Data
public class EChartsLineVO {

    private List<String> times;

    private List<String> datas;
}
