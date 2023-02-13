package com.vanvov.modules.template.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.queue.SendService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.CommonUtils;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptCanvas;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {

    private final EptPriceTagMapper priceTagMapper;

    private final ScheduledExecutorService executorService;

    private final SendService sendService;

    private final RedisCacheService redisCacheService;

    private final GoodsUtils goodsUtils;

    private final CommonUtils commonUtils;

    /**
     * 模版 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptTemplateVo> mListPage(EptTemplateVo vo) {
        IPage<EptTemplateVo> page = new Page<>();
        if (vo == null) {
            vo = new EptTemplateVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptTemplateVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptTemplateVo> mList(EptTemplateVo vo) {
        if (vo == null) new EptTemplateVo();
        List<EptTemplateVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }


    /**
     * @param vo 多门店参数
     * @param jo 模板数据
     */
    @GenParamValue(scope = true)
    @Override
    public EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo) {
        EptTemplateJson value = JSON.parseObject(jo.toJSONString(), EptTemplateJson.class);
        EptCanvas stage = value.getStage();
        if (stage == null) {
            throw new CustomException("stage is null");
        }
        if (value.getTemplateList() == null || value.getTemplateList().size() == 0) {
            throw new CustomException("not any shape in the template");
        }
        if (StringUtils.isBlank(stage.getName())) {
            throw new CustomException("please input the template name");
        }
        if (stage.getResolutionId() == null || stage.getResolutionId().length() == 0) {
            throw new CustomException("please chose the template size");
        }
        if (StringUtils.isBlank(stage.getTemplateColor())) {
            throw new CustomException("please chose the template color");
        }

        EptTemplate template = new EptTemplate();
        template.setDeptId(vo.getDeptId());
        template.setScale(stage.getScale());
        template.setTemplateName(stage.getName());
        template.setTemplateColor(stage.getDeviceColor());
        template.setTemplateResolution(Long.valueOf(stage.getResolutionId()));
        template.setTemplateData(jo.toJSONString());
        // 模板ID
        Long id = stage.getId();
        if (id == null) {
            // 模板名称已存在
            if (lambdaQuery().eq(EptTemplate::getTemplateName, stage.getName()).count() > 0) {
                throw new CustomI18nException("input.exists.data", stage.getName());
            }
            id = StrUtils.snowId();
        }
        template.setTemplateId(id);
        // 生成预览图
        BufferedImage cache = ImageDrawUtils.drawPreview(value);
        String relativePath = FileUtils.bufferImageToFile(VanvConfig.getTemplateImagePath(), id, "png", cache, VanvConfig.getProfile());
        template.setImgSrc(VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath);
        if (!saveOrUpdate(template)) {
            throw new CustomException("模板添加/更新失败");
        }
        // 存储模板数据
        redisCacheService.setObjectCache(RedisKey.TEMPLATE_CACHE + id, jo);
        // 批量更新
        batchPush(template, value);
        return template;
    }

    /**
     * @param template 模板
     * @param json     模板数据
     */
    @Override
    public void batchPush(EptTemplate template, EptTemplateJson json) {
        // 查询所有关联的价签
        List<EptPriceTag> tags = priceTagMapper.selectList(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, template.getTemplateId()));
        // 没有相关联的价签
        if (tags == null || tags.size() == 0) return;
        // 查询基站
        Map<Long, String> mStation = commonUtils.stationsMap(tags);
        if (mStation.isEmpty()) return;
        // 查询商品
        Map<Long, EptGoods> mGoods = commonUtils.goodsMap(tags);
        if (mGoods.isEmpty()) return;
        // 绘制静态部分
        EptCanvas canvas = json.getStage();
        // 画布
        BufferedImage buffer = ImageUtils.createWhiteBufferImage(canvas.getWidth(), canvas.getHeight());
        // 静态组件
        List<EptTemplateBytes> templateBytes = ImageDrawUtils.shareShape(json.getTemplateList(), canvas);
        // 翻转角度
        final int degree = commonUtils.degree(canvas.getResolutionId());
        // 转byte数组复用
        byte[] bytes;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // 拷贝数据
            ImageIO.write(buffer, "bmp", out);
            bytes = out.toByteArray();
        } catch (IOException e) {
            throw new CustomI18nException("template.draw.to.bytes.err", e);
        }
        // 启用多线程执行
        for (EptPriceTag tag : tags) {
            if (!mGoods.containsKey(tag.getGoodsId())) {
                log.warn(tag.getTagCode() + "not found goods");
                continue;
            }
            // 延迟100ms 发送
            executorService.schedule(() -> {
                BufferedImage image;
                List<EptTemplateBytes> templateBytesList = new ArrayList<>(templateBytes);
                // 商品数据
                EptGoods eptGoods = mGoods.get(tag.getGoodsId());
                try {
                    Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);
                    // 绘制动态部分
                    templateBytesList.addAll(ImageDrawUtils.dynamicShape(json.getTemplateList(), obj, canvas));
                    // 渲染模板
                    image = ImageDrawUtils.drawBytesToCanvas(bytes, templateBytesList);
                    // 图片
                    String src = sendService.tagFile(tag.getTagId(), image);
                    // 设置价签预览图
                    tag.setImgSrc(src);

                    if (priceTagMapper.updateById(tag) == 0) {
                        log.warn(tag.getTagCode() + "更新失败");
                        return;
                    }
                } catch (IOException | WriterException e) {
                    throw new CustomI18nException("other.template.render.err", e);
                } finally {
                    System.gc();
                }

                if (!mStation.containsKey(tag.getStationId())) {
                    log.warn(tag.getTagCode() + "not found station");
                    return;
                }

                String num = mStation.get(tag.getStationId());
                if (num == null || num.length() == 0) {
                    log.error(tag.getTagCode() + "没有对应的基站编码 ");
                    return;
                }

                String str = sendService.extractPixels(tag.getTagId(), templateBytesList, canvas.getWidth(), canvas.getHeight(), degree, canvas.getDeviceColor());

                sendService.sendTagImage(eptGoods, tag, num, str);

            }, 100, TimeUnit.MILLISECONDS);
        }
    }
}