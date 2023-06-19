package com.vanvov.modules.priceTag.vo;

import com.vanvov.modules.common.annotation.I18n;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/19
 */
@Setter
@Getter
@ToString
public final class TagBatchVo {
    @I18n("tag.batch.station")
    private String stationNum;
    @I18n("tag.batch.code")
    private String tagCode;
    @I18n("tag.batch.size")
    private String resolution;
    @I18n("tag.batch.color")
    private String color;
}
