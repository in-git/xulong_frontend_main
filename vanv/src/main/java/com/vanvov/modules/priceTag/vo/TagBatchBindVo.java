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
public final class TagBatchBindVo {
    @I18n("tag.batch.template.name")
    private String templateName;
    @I18n("tag.batch.barcode")
    private String goodLineCode;
    @I18n("tag.batch.code")
    private String tagCode;
}
