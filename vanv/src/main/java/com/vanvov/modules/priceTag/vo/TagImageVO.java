package com.vanvov.modules.priceTag.vo;

import lombok.Data;

/**
 * @description: 价签图
 * @author: Mao
 * @create: 2021-11-09 17:16
 */
@Data
public class TagImageVO {

    private String tagCode;

    /**
     * 模板图base64
     */
    private String imageStr;
}
