package com.vanvov.modules.goods.goods.bo;

import com.vanvov.modules.priceTag.vo.TagImageVO;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @description: 商品信息
 * @author: Mao
 * @create: 2021-11-09 16:58
 */
@Data
public class GoodsInfoRspBO {

    private String action = "goodsInfoRsp";

    private String goodsId;

    private Long updateTime;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 条形码
     */
    private String barCode;

    /**
     * 计价单位
     */
    private String salesUnit;

    /**
     * 零售价
     */
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    private BigDecimal salePrice;

    /**
     * 二维码URL
     */
    private String qrcodeUrl;

    /**
     * 扩展字段
     */
    private Map<String, Object> expand;

    private List<TagImageVO> tags;
}
