package com.vanvov.quartz.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @description: 价签离线检测
 * @author: Mao
 * @create: 2021-10-12 14:51
 */
@Component("priceTagStatusCheck")
public class PriceTagStatusCheck {

    @Autowired
    private IEptPriceTagService priceTagService;

    /**
     * 离线检测
     * @param hours 超过多少小时算离线
     */
    public void offline(Integer hours) {
        DateTime safe = DateUtil.offsetHour(new Date(), -1 * hours);
        priceTagService.lambdaUpdate().set(EptPriceTag::getStatus, 1).lt(EptPriceTag::getLastOnlineTime, safe).update();
    }
}
