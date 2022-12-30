package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.*;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 回应设备商品列表
 * @date 2022/12/15
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@ToString
public class GoodsFetch extends Topic {

    private List<Goods> goods;

    @Override
    public void setAction(String action) {
        super.setAction(action);
    }

    @Override
    public String getAction() {
        return "goodsListRsp";
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + getStationNum() + "/goods/list";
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
