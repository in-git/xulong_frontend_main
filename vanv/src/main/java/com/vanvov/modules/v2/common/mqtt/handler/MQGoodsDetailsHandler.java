package com.vanvov.modules.v2.common.mqtt.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.v2.common.mqtt.topic.GoodsDetails;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 请求商品详情
 * @author: Mao
 * @create: 2021-11-09 16:51
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("goodsInfoReq")
public class MQGoodsDetailsHandler implements MqttMessageHandler {
    private final MqttService mqttService;

    private final IEptGoodsService goodsService;

    private final IEptGoodsExpandService eptGoodsExpandService;

    private final IEptGoodsFieldService eptGoodsFieldService;

    private final IEptPriceTagService priceTagService;

    @Override
    public void process(JSONObject jo) {
        String stationNum = jo.getString("stationNum");
        String goodsId = jo.getString("goodsId");
        if (StringUtils.isBlank(stationNum) || StringUtils.isBlank(goodsId)) {
            log.warn("缺少商品ID或基站编码");
            return;
        }
        EptGoods goods = goodsService.getById(goodsId);
        if (goods == null) {
            log.warn("没有找到与[" + goodsId + "]相关的商品");
            return;
        }

        GoodsDetails details = CglibBeanCopierUtils.copyProperties(goods, GoodsDetails.class);
        // 秒级时间戳
        details.setUpdateTime((new Date().getTime()) / 1000);

        Map<String, String> expand = new HashMap<>();
        Map<Long, EptGoodsExpand> mExpand = eptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId())).stream().collect(Collectors.toMap(EptGoodsExpand::getFieldId, t -> t, (t1, t2) -> t1));

        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0");
        eptGoodsFieldService.list(wrapper).forEach(t -> {
            if (mExpand.containsKey(t.getFieldId())) {
                expand.put(t.getFieldCode(), mExpand.get(t.getFieldId()).getValue());
            }
        });

        details.setExpand(expand);
        // 已绑定的价签
        List<EptPriceTag> list = priceTagService.lambdaQuery().eq(EptPriceTag::getGoodsId, goodsId).list();
        // fixme 待确认无数据是否需要推送空数组
        if (list == null || list.size() == 0) {
            log.warn("没有与商品[" + goods.getGoodsName() + "]绑定的价签");
            return;
        }

        List<GoodsDetails.GoodsTags> goodsTags = list.stream().filter(t -> StringUtils.isNotBlank(t.getImgSrc())).map(t -> {
            GoodsDetails.GoodsTags tag = new GoodsDetails.GoodsTags();
            tag.setTagCode(t.getTagCode());
            // fixme 传相对路径，重构完模板模块后加入[http://host:port/epts-api]域名部分
            tag.setImageStr(t.getImgSrc());
            return tag;
        }).collect(Collectors.toList());

        details.setTags(goodsTags);
        // 推给基站
        mqttService.send(details.sendAddr(), JSON.toJSONBytes(details, SerializerFeature.WriteMapNullValue));
    }
}
