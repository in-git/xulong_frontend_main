package com.vanvov.modules.v2.common.mqtt.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.v2.common.mqtt.topic.GoodsFetch;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 请求商品列表
 * @author: Mao
 * @create: 2021-11-09 16:34
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("goodsListReq")
public class MQGoodFetchHandler implements MqttMessageHandler {
    private final IEptGoodsService goodsService;

    private final MqttService mqttService;

    @Override
    public void process(JSONObject jo) {
        String stationNum = jo.getString("stationNum");
        if (StringUtils.isBlank(stationNum)) {
            log.warn("缺少基站编号 {}", jo);
            return;
        }

        List<EptGoods> eptGoods = goodsService.lambdaQuery().list();
        // fixme 待确认无数据是否需要推送空数组
        if (eptGoods == null || eptGoods.size() == 0) {
            log.debug("服务器中没有商品 {}", jo);
            return;
        }
        List<GoodsFetch.Goods> goodsList = eptGoods.stream().filter(t -> t.getGoodsId() != null)
                .map(t -> {
                    GoodsFetch.Goods goods = new GoodsFetch.Goods();
                    goods.setGoodsId(String.valueOf(t.getGoodsId()));

                    Date date = Optional.ofNullable(t.getUpdateTime()).orElse(Optional.ofNullable(t.getCreateTime()).orElse(new Date()));

                    goods.setUpdateTime(date.getTime() / 1000);
                    return goods;
                }).collect(Collectors.toList());

        GoodsFetch topic = new GoodsFetch();
        topic.setGoods(goodsList);

        mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue));
    }
}
