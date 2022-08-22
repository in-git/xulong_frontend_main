package com.vanvov.modules.goods.goods.service.impl;

import java.util.List;

import cn.hutool.core.util.StrUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.goods.bo.EptGoodsQueryBo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;

/**
 * 商品信息Service业务层处理
 *
 * @author vanv
 * @date 2021-10-09
 */
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {

	@Autowired
    private IEptGoodsExpandService iEptGoodsExpandService;
	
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

	@Override
	public String importGoods(List<EptGoodsImportTemplateVo> goodsList, Boolean isUpdateSupport, String operName) {
		// TODO Auto-generated method stub
		if(CollUtil.isEmpty(goodsList)) {
			throw new CustomException("导入商品数据不能为空！");
		}
        int rowNum = 1;
		int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptGoodsImportTemplateVo goods : goodsList) {
            ++rowNum;
            if(goods == null || StrUtil.isBlank(goods.getGoodsName()) || StrUtil.isBlank(goods.getBarCode()) || goods.getRetailPrice() == null){
                throw new CustomException("导入失败<br/>第"+rowNum+"行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            try {
                // 验证是否存在这个商品
            	LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptGoods::getBarCode, goods.getBarCode());
                EptGoods eptGoods = baseMapper.selectOne(wrapper);
                if (Validator.isNull(eptGoods)) {
                	EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                	tGoods.setCreateBy(operName);
                	baseMapper.insert(tGoods);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、商品 " + goods.getGoodsName() + " 导入成功");
                } else if (isUpdateSupport) {
                	EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                	tGoods.setUpdateBy(operName);
                	tGoods.setGoodsId(eptGoods.getGoodsId());
                    baseMapper.updateById(tGoods);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、商品 " + goods.getGoodsName() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、商品 " + goods.getGoodsName() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、商品 " + goods.getGoodsName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
		return successMsg.toString();
	}

	@Override
	public String batchChangePrice(List<EptGoodsPriceTemplateVo> goodsList, Boolean isUpdateSupport, String operName) {
		// TODO Auto-generated method stub
		if(CollUtil.isEmpty(goodsList)) {
			throw new CustomException("导入商品数据不能为空！");
		}
        int rowNum = 1;
		int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptGoodsPriceTemplateVo goods : goodsList) {
            ++rowNum;
            if(goods == null || StrUtil.isBlank(goods.getBarCode()) || goods.getRetailPrice() == null){
                throw new CustomException("导入失败<br/>第"+rowNum+"行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            try {
                // 验证是否存在这个商品
            	LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptGoods::getBarCode, goods.getBarCode());
                EptGoods eptGoods = baseMapper.selectOne(wrapper);
                if (Validator.isNotNull(eptGoods)) {
                	EptGoods tGoods = BeanUtil.toBean(goods, EptGoods.class);
                	tGoods.setUpdateBy(operName);
                	tGoods.setGoodsId(eptGoods.getGoodsId());
                    baseMapper.updateById(tGoods);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、商品条形码 " + goods.getBarCode() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、商品条形码 " + goods.getBarCode() + " 不存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、商品条形码 " + goods.getBarCode() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new CustomException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
		return successMsg.toString();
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
		if(CollUtil.isNotEmpty(vos)) {
			for(EptGoodsVo vo : vos) {
				vo.setExpands(iEptGoodsExpandService.findExpandGoodsId(vo.getGoodsId(), false));
			}
		}
		return vos;
	}


}
