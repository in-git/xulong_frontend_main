package com.vanvov.mqtt.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.constant.TopicConstants;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.goods.bo.GoodsInfoRspBO;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.TagImageVO;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @description: 请求商品详情
 * @author: Mao
 * @create: 2021-11-09 16:51
 */
@Service("goodsInfoReq")
public class GoodsInfoReqHandler implements MqttMessageHandler {

    @Autowired
    private MqttService mqttService;

    @Autowired
    private IEptGoodsService goodsService;

    @Autowired
    private IEptGoodsExpandService goodsExpandService;

    @Autowired
    private IEptPriceTagService priceTagService;

    @Override
    public void process(JSONObject jo) {
        String stationNum = jo.getStr("stationNum");
        String goodsId = jo.getStr("goodsId");
        EptGoods goods = goodsService.getById(goodsId);

        GoodsInfoRspBO bo = new GoodsInfoRspBO();
        BeanUtils.copyProperties(goods, bo);
        Date date = Optional.ofNullable(goods.getUpdateTime()).orElse(goods.getCreateTime());
        bo.setUpdateTime(date.getTime()/1000);
        bo.setGoodsId(goods.getGoodsId().toString());
        Map<String, Object> expand = new HashMap<>();
        List<EptGoodsExpandVo> expandVos  = goodsExpandService.findExpandGoodsId(goods.getGoodsId(), false);
        for(EptGoodsExpandVo expandVo : expandVos){
            expand.put(expandVo.getFieldCode(), expandVo.getValue());
        }
        bo.setExpand(expand);

        List<EptPriceTag> list = priceTagService.lambdaQuery().eq(EptPriceTag::getGoodsId, goodsId).list();
        List<TagImageVO> vos = new ArrayList<>();
        for (EptPriceTag tag : list) {
            TagImageVO vo = new TagImageVO();
            vo.setTagCode(tag.getTagCode());
            vo.setImageStr(tag.getTagPhoto());
            vos.add(vo);
        }
        bo.setTags(vos);

        mqttService.send(TopicConstants.goodsInfoRsp(stationNum),
                JSON.toJSONString(bo, SerializerFeature.WriteMapNullValue));
    }
}
