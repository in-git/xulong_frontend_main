package com.vanvov.modules.common.queue;


import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发业务处理
 */
public interface SendService {
    /**
     * 价签刷新下发
     *
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    void sendTagImage(EptGoods goods, EptPriceTag tag, String num, String img);

    /**
     * 存储价签图片
     *
     * @param id    价签ID
     * @param image 渲染图片
     */
    String tagFile(Long id, BufferedImage image);

    /**
     * @param id     价签ID
     * @param bytes  源图
     * @param width  渲染宽度
     * @param height 渲染高度
     * @param degree 旋转
     * @param color  抖动颜色
     */
    String extractPixels(Long id, List<EptTemplateBytes> bytes, int width, int height, int degree, String color);

    /**
     * 读取模板数据
     *
     * @param templateId 模板ID
     */
    EptTemplateJson readCacheTemplate(Long templateId);
}