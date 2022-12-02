package com.vanvov.modules.v2.send;


import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.v2.mqtt.topic.BackstageTopic;

import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发处理
 */
public interface SendService {
    /**
     * 模板更新更新价签
     *
     * @param data 模板数据
     */
    void tplUpgradeBachPrice(JSONObject data);

    /**
     * @param topics 消息列表
     */
    void updateTags(List<BackstageTopic> topics);
}
