package com.vanvov.mqtt.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.bo.PriceTag;
import com.vanvov.modules.priceTag.bo.PriceTagInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 处理上报的价签信息
 * @author: Mao
 * @create: 2021-10-11 13:47
 */
@Service("priceTagInfo")
public class PriceTagInfoHandler implements MqttMessageHandler{

    @Autowired
    private IEptStationService stationService;

    @Autowired
    private EptPriceTagMapper priceTagMapper;

    @Override
    public void process(JSONObject jo) {
        PriceTagInfo info = JSONUtil.toBean(jo, PriceTagInfo.class);
        //更新基站价签数量
        stationService.lambdaUpdate().set(EptStation::getRangeTag, info.getRangeTag())
                .eq(EptStation::getStationNum, info.getStationNum()).update();
        //更新价签状态
        List<PriceTag> tags = info.getTags();
        if (tags != null && tags.size() > 0) {
            List<PriceTag> collect = tags.stream().filter(x -> !"0".equals(x.getRssi())).collect(Collectors.toList());
            priceTagMapper.updateTagStatus(collect);
        }
    }
}
