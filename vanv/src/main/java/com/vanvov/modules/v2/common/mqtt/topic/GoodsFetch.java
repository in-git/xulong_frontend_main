package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 回应设备商品列表
 * @date 2022/12/15
 */
@Getter
@Setter
@ToString
public class GoodsFetch extends Topic {

    private List<Goods> goods;

    public GoodsFetch() {
        super("goodsListRsp");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/goods/list";
    }

    @NoArgsConstructor
    @Getter
    @Setter
    @ToString
    public static class Goods {
        /**
         * 商品ID
         */
        private String goodsId;
        /**
         * 更新时间戳
         */
        private long updateTime;
    }
}
