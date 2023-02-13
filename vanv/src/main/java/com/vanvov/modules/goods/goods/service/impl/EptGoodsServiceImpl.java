package com.vanvov.modules.goods.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.queue.SendService;
import com.vanvov.modules.common.utils.CommonUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceUpdate;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.template.json.EptCanvas;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {

    private final IEptGoodsFieldService iEptGoodsFieldService;

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final EptPriceTagMapper priceTagMapper;

    private final TokenService tokenService;

    private final SendService sendService;

    private final GoodsUtils goodsUtils;

    private final CommonUtils commonUtils;

    private final ScheduledExecutorService executorService;

    /**
     * 商品 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptGoodsVo> mListPage(EptGoodsVo vo) {
        IPage<EptGoodsVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptGoodsVo> mList(EptGoodsVo vo) {
        if (vo == null) new EptGoodsVo();
        List<EptGoodsVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public EptGoodsVo getGoods(EptGoods obj) {
        EptGoodsVo goods = new EptGoodsVo();
        CglibBeanCopierUtils.copyProperties(obj, goods);

        Map<Long, EptGoodsExpand> mExpand = iEptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId())).stream().collect(Collectors.toMap(EptGoodsExpand::getFieldId, t -> t, (t1, t2) -> t1));

        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0");
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        goods.setExpands(list.stream().map(t -> {
            EptGoodsExpandVo vo = new EptGoodsExpandVo();
            CglibBeanCopierUtils.copyProperties(t, vo);
            if (mExpand.containsKey(t.getFieldId())) {
                CglibBeanCopierUtils.copyProperties(mExpand.get(t.getFieldId()), vo);
            }
            return vo;
        }).collect(Collectors.toList()));

        return goods;
    }

    /**
     * @param vo 批量更新价签
     */
    @Override
    public void batchPush(EptGoodsVo vo) {
        List<EptPriceTag> tags = priceTagMapper.selectList(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getGoodsId, vo.getGoodsId()));
        if (tags == null || tags.size() == 0) {
            log.warn("没有查询到与商品[" + vo.getGoodsName() + "]绑定的价签");
            return;
        }
        Map<Long, String> mStation = commonUtils.stationsMap(tags);
        if (mStation.isEmpty()) return;
        // 商品数据
        EptGoods eptGoods = CglibBeanCopierUtils.copyProperties(vo, EptGoods.class);
        Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);
        for (EptPriceTag tag : tags) {
            executorService.schedule(() -> {
                EptTemplateJson json = sendService.readCacheTemplate(tag.getTemplateId());
                if (json == null) {
                    log.warn("价签[" + tag.getTagCode() + "]没有查询到模板数据");
                    return;
                }
                // 绘制静态部分
                EptCanvas canvas = json.getStage();
                // 画布
                BufferedImage image = ImageUtils.createWhiteBufferImage(canvas.getWidth(), canvas.getHeight());
                // 静态组件
                List<EptTemplateBytes> templateBytes = ImageDrawUtils.shareShape(json.getTemplateList(), canvas);
                try {
                    // 绘制动态部分
                    templateBytes.addAll(ImageDrawUtils.dynamicShape(json.getTemplateList(), obj, canvas));
                } catch (WriterException e) {
                    System.gc();
                    log.error("模板渲染出错，请联系管理员", e);
                    return;
                }
                // 渲染模板
                ImageDrawUtils.drawBytesToCanvas(image, templateBytes);
                // 图片
                String src = sendService.tagFile(tag.getTagId(), image);
                tag.setImgSrc(src);
                if (priceTagMapper.updateById(tag) == 0) {
                    log.error("价签[" + tag.getTagCode() + "]信息更新错误");
                    return;
                }
                // 查询基站
                String num = mStation.get(tag.getStationId());
                if (StringUtils.isBlank(num)) {
                    log.warn("价签未绑定基站");
                    return;
                }
                // 翻转角度
                int degree = commonUtils.degree(tag.getTagResolution());

                String str = sendService.extractPixels(tag.getTagId(), templateBytes, canvas.getWidth(), canvas.getHeight(), degree, canvas.getDeviceColor());

                sendService.sendTagImage(eptGoods, tag, num, str);

            }, 100, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public String batchChangePrice(List<EptGoodsPriceUpdate> goodsList, boolean isUpdateSupport, String opera) {
        if (goodsList == null || goodsList.size() == 0) {
            throw new CustomException(MessageUtils.message("poi.read.invalid"));
        }
        List<EptGoodsPriceUpdate> vos = goodsList.stream().filter(t -> {
            // 空值
            if (t == null) return false;
            // 条码空值
            return !StringUtils.isBlank(t.getBarCode());
        }).collect(Collectors.toList());

        if (vos.size() == 0) {
            throw new CustomException("goods.batch.price.barcode.notnull");
        }

        StringBuilder failure = new StringBuilder();

        int count = 0;

        for (EptGoodsPriceUpdate t : vos) {
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.notfound", t.getBarCode())).append("、");
                continue;
            }
            // 验证是否存在这个商品
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EptGoods::getBarCode, t.getBarCode());
            EptGoods eptGoods = getOne(wrapper);
            if (eptGoods == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.notfound.goods", t.getBarCode())).append("、");
                continue;
            }
            eptGoods.setRetailPrice(t.getRetailPrice());
            eptGoods.setMemberPrice(t.getMemberPrice());
            eptGoods.setSalePrice(t.getSalePrice());
            if (!updateById(eptGoods)) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.detail", eptGoods.getGoodsName())).append("、");
            }
            count++;
        }

        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";
        if (count == 0) {
            throw new CustomException(MessageUtils.message("goods.batch.price.err", message));
        }
        return MessageUtils.message("goods.batch.price.success", count, (vos.size() - count), vos.size(), message);
    }

    /**
     * 值转对象
     *
     * @param goodId  商品ID
     * @param expands 扩展属性
     * @param mFields 有效属性
     */
    private static List<EptGoodsExpand> map2GoodsExpand(long goodId, Map<String, String> expands, Map<String, Long> mFields) {

        List<EptGoodsExpand> expandList = new ArrayList<>();

        for (Map.Entry<String, String> entry : expands.entrySet()) {
            if (mFields.containsKey(entry.getKey())) {
                EptGoodsExpand expand = new EptGoodsExpand();
                expand.setGoodsId(goodId);
                expand.setFieldId(mFields.get(entry.getKey()));
                expand.setValue(String.valueOf(entry.getValue()));
                expandList.add(expand);
            }
        }

        return expandList;
    }

    @Override
    public String importGoods(List<EptGoodsImportTemplateVo> goodsList, boolean isUpdateSupport, String username) {

        if (goodsList == null || goodsList.size() == 0) {
            throw new CustomException(MessageUtils.message("poi.read.invalid"));
        }
        // 查询出已存在的商品
        Map<String, EptGoods> mGoods = list().stream().collect(Collectors.toMap(EptGoods::getBarCode, t -> t, (v1, v2) -> v1));
        // 错误消息
        StringBuilder failure = new StringBuilder();
        // 过滤无效商品
        List<EptGoodsImportTemplateVo> list = goodsList.stream().filter(t -> {
            // 空值或没有商品名
            if ((t == null || StringUtils.isBlank(t.getGoodsName()))) {
                return false;
            }
            // 没有条码
            if (StringUtils.isBlank(t.getBarCode())) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.notfound.barcode", t.getGoodsName())).append("、");
                return false;
            }
            // 没有价格
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.notfound.retail.price", t.getGoodsName())).append("、");
                return false;
            }
            if (t.getMemberPrice() == null) {
                t.setMemberPrice(t.getRetailPrice());
            }
            if (t.getSalePrice() == null) {
                t.setSalePrice(t.getRetailPrice());
            }
            //有条码但不允许更新操作
            if (!isUpdateSupport && mGoods.containsKey(t.getBarCode())) {
                failure.append("<br/>").append(MessageUtils.message("input.exists.data", t.getGoodsName())).append("、");
                return false;
            }
            return true;
        }).collect(Collectors.toList());

        if (list.size() == 0) {
            String message = failure.toString();
            throw new CustomException(MessageUtils.message("goods.batch.err", goodsList.size(), message.substring(0, message.length() - 1)));
        }
        // 门店
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        // 有效的扩展字段
        Map<String, Long> mFields = iEptGoodsFieldService.list(new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getStatus, "0")).stream().collect(Collectors.toMap(EptGoodsField::getFieldName, EptGoodsField::getFieldId, (v1, v2) -> v1));
        // 执行成功数量
        int count = 0, update = 0;
        // 写入操作
        for (EptGoodsImportTemplateVo vo : list) {

            EptGoods goods = CglibBeanCopierUtils.copyProperties(vo, EptGoods.class);

            EptGoods eptGoods = mGoods.get(vo.getBarCode());
            // 做新增操作
            if (eptGoods == null) {
                goods.setDeptId(sysUser.getDeptId());
                // 新增
                goods.setCreateBy(username);
                if (!save(goods)) {
                    failure.append(MessageUtils.message("input.insert.err", vo.getGoodsName())).append("、");
                    continue;
                }

                count++;

                // 新增扩展字段
                if (vo.getExpands() != null) {
                    List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                    if (!iEptGoodsExpandService.saveBatch(expandList)) {
                        failure.append(MessageUtils.message("goods.batch.expand.fail", goods.getGoodsName())).append("、");
                    }
                }
                continue;
            }

            // 执行更新
            goods.setGoodsId(eptGoods.getGoodsId());
            goods.setUpdateBy(username);
            if (!updateById(goods)) {
                failure.append(MessageUtils.message("input.update.err", vo.getGoodsName())).append("、");
            }

            update++;

            // 更新扩展字段
            if (vo.getExpands() != null) {
                // 删除原有的扩展字段
                iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
                List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                if (!iEptGoodsExpandService.saveBatch(expandList)) {
                    failure.append(MessageUtils.message("goods.batch.expand.fail", eptGoods.getGoodsName()));
                }
            }
        }

        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";

        if ((list.size() - count - update) > 0) {
            throw new CustomException(MessageUtils.message("goods.batch.err", message));
        }

        return MessageUtils.message("goods.batch.success", count, update, count + update, message);
    }

}