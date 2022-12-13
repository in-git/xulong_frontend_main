package com.vanvov.modules.goods.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品信息Service业务层处理
 *
 * @author vanv
 * @date 2021-10-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final IEptGoodsFieldService iEptGoodsFieldService;

    @Override
    public TableDataInfo<EptGoodsVo> queryPageList(EptGoodsQueryBo bo) {
        Page<EptGoodsVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptGoodsVo> queryList(EptGoodsQueryBo bo) {
        Page<EptGoodsVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public List<EptGoodsVo> findGoods() {
        // TODO Auto-generated method stub
        return this.baseMapper.findGoods();
    }

    /**
     * 值转对象
     *
     * @param goodId  商品ID
     * @param expands 扩展属性
     * @param mFields 有效属性
     * @return
     */
    private static List<EptGoodsExpand> map2GoodsExpand(long goodId, Map<String, String> expands, @NotNull Map<String, Long> mFields) {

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
            throw new CustomException(MessageUtils.message("goods.excel.empty"));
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
                failure.append("<br/>").append(MessageUtils.message("goods.barcode.found", t.getGoodsName())).append("、");
                return false;
            }
            // 没有价格
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.retail.price.found", t.getGoodsName())).append("、");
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
                failure.append("<br/>").append(MessageUtils.message("goods.excel.exist", t.getGoodsName())).append("、");
                return false;
            }
            return true;
        }).collect(Collectors.toList());

        if (list.size() == 0) {
            String message = failure.toString();
            throw new CustomException(MessageUtils.message("goods.excel.error.message", goodsList.size(), message.substring(0, message.length() - 1)));
        }
        // 有效的扩展字段
        Map<String, Long> mFields = iEptGoodsFieldService.list(new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getStatus, "0")).stream().collect(Collectors.toMap(EptGoodsField::getFieldName, EptGoodsField::getFieldId, (v1, v2) -> v1));
        // 执行成功数量
        int count = 0, update = 0;
        // 写入操作
        for (EptGoodsImportTemplateVo vo : list) {

            EptGoods goods = BeanUtil.toBean(vo, EptGoods.class);

            EptGoods eptGoods = mGoods.get(vo.getBarCode());
            // 做新增操作
            if (eptGoods == null) {
                // 新增
                goods.setCreateBy(username);
                if (!save(goods)) {
                    failure.append(MessageUtils.message("goods.excel.insert.fail", vo.getGoodsName())).append("、");
                    continue;
                }

                count++;

                // 新增扩展字段
                if (vo.getExpands() != null) {
                    List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                    if (!iEptGoodsExpandService.saveBatch(expandList)) {
                        failure.append(MessageUtils.message("goods.expand.fail", goods.getGoodsName())).append("、");
                    }
                }
                continue;
            }

            // 执行更新
            goods.setGoodsId(eptGoods.getGoodsId());
            goods.setUpdateBy(username);
            if (!updateById(goods)) {
                failure.append(MessageUtils.message("goods.excel.update.fail", vo.getGoodsName())).append("、");
            }

            update++;

            // 更新扩展字段
            if (vo.getExpands() != null) {
                // 删除原有的扩展字段
                iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
                List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                if (!iEptGoodsExpandService.saveBatch(expandList)) {
                    failure.append(MessageUtils.message("goods.expand.fail", eptGoods.getGoodsName()));
                }
            }
        }

        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";

        if ((list.size() - count - update) > 0) {
            throw new CustomException(MessageUtils.message("goods.excel.error.message", message));
        }

        return MessageUtils.message("goods.excel.success.message", count, update, count + update, message);
    }

    @Override
    public String batchChangePrice(List<EptGoodsPriceTemplateVo> goodsList, Boolean isUpdateSupport, String operaName) {

        if (goodsList == null || goodsList.size() == 0) {
            throw new CustomException(MessageUtils.message("goods.excel.empty"));
        }
        List<EptGoodsPriceTemplateVo> vos = goodsList.stream().filter(t -> {
            // 空值
            if (t == null) return false;
            // 条码空值
            return !StringUtils.isBlank(t.getBarCode());
        }).collect(Collectors.toList());

        if (vos.size() == 0) {
            throw new CustomException("goods.barcode.invalid");
        }

        StringBuilder failure = new StringBuilder();

        int count = 0;

        for (EptGoodsPriceTemplateVo t : vos) {
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("barcode.price.found", t.getBarCode())).append("、");
                continue;
            }
            // 验证是否存在这个商品
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EptGoods::getBarCode, t.getBarCode());
            EptGoods eptGoods = getOne(wrapper);
            if (eptGoods == null) {
                failure.append("<br/>").append(MessageUtils.message("barcode.goods.found", t.getBarCode())).append("、");
                continue;
            }
            eptGoods.setRetailPrice(t.getRetailPrice());
            eptGoods.setMemberPrice(t.getMemberPrice());
            eptGoods.setSalePrice(t.getSalePrice());
            if (!updateById(eptGoods)) {
                failure.append("<br/>").append(MessageUtils.message("barcode.goods.change", eptGoods.getGoodsName())).append("、");
            }
            count++;
        }

        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";
        if (count == 0) {
            throw new CustomException(MessageUtils.message("goods.batch.change.price", message));
        }
        return MessageUtils.message("goods.batch.success.message", count, (vos.size() - count), vos.size(), message);
    }

    @Override
    public boolean verifyBarCode(Long goodsId, String barCode) {
        // TODO Auto-generated method stub
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoods::getBarCode, barCode);
        wrapper.ne((goodsId != null && goodsId > 0), EptGoods::getGoodsId, goodsId);
        Integer count = baseMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public List<EptGoodsVo> findGoodsByTemplateId(Long templateId) {
        // TODO Auto-generated method stub
        List<EptGoodsVo> vos = this.baseMapper.findGoodsByTemplateId(templateId);
        if (CollUtil.isNotEmpty(vos)) {
            for (EptGoodsVo vo : vos) {
                vo.setExpands(iEptGoodsExpandService.findExpandGoodsId(vo.getGoodsId(), false));
            }
        }
        return vos;
    }


    /**
     * @return 查找到的对应的商品对象
     * @author zsj
     * @DateTime 2021年11月24日
     * @serverComment 根据条码获得商品信息
     */
    @Override
    public EptGoodsVo findGoodsByBarcode(String barCode) {
        return this.getBaseMapper().findGoodsByBarcode(barCode);
    }
}
