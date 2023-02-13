package com.vanvov.modules.station.vo;

import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.resolution.domain.EptResolution;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 16:28
 * @description:
 */
@Getter
@Setter
@ToString
public class EptStationTagsVo extends EptPriceTag {

    private EptResolution resolution;

}
