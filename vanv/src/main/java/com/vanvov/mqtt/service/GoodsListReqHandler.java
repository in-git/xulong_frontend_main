package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.vanvov.common.constant.TopicConstants;
import com.vanvov.modules.goods.goods.bo.GoodsListRspBO;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.GoodsIdVO;
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @description: 请求商品列表
 * @author: Mao
 * @create: 2021-11-09 16:34
 */
@Service("goodsListReq")
public class GoodsListReqHandler implements MqttMessageHandler{

    @Autowired
    private IEptGoodsService goodsService;

    @Autowired
    private MqttService mqttService;

    @Override
    public void process(JSONObject jo) {
        String stationNum = jo.getStr("stationNum");
        List<EptGoods> list = goodsService.lambdaQuery().list();
        List<GoodsIdVO> goods = new ArrayList<>();
        for (EptGoods item : list) {
            GoodsIdVO vo = new GoodsIdVO();
            vo.setGoodsId(item.getGoodsId().toString());
            Date date = Optional.ofNullable(item.getUpdateTime()).orElse(item.getCreateTime());
            vo.setUpdateTime(date.getTime()/1000);
            goods.add(vo);
        }
        GoodsListRspBO bo = new GoodsListRspBO();
        bo.setStationNum(stationNum);
        bo.setGoods(goods);
        mqttService.send(TopicConstants.goodsListRsp(stationNum), JSON.toJSONString(bo));
    }
}
