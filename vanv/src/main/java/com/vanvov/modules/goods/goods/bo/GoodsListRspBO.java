package com.vanvov.modules.goods.goods.bo;

import com.vanvov.modules.goods.goods.vo.GoodsIdVO;
import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: Mao
 * @create: 2021-11-09 16:46
 */
@Data
public class GoodsListRspBO {

    private String action = "goodsListRsp";

    private String stationNum;

    private List<GoodsIdVO> goods;
}
