package com.vanvov.modules.template.service.impl;

    import com.vanvov.common.utils.PageUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.core.page.TableDataInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.enums.TemplateStatus;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.vo.EptTemplateVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import com.vanvov.modules.template.service.IEptTemplateService;

import java.util.List;

/**
 * 模板管理Service业务层处理
 *
 * @author vanv
 * @date 2022-03-11
 */
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {

	@Autowired
	private IEptPriceTagService iEptPriceTagService;
	
    @Override
    public TableDataInfo<EptTemplateVo> queryPageList(EptTemplateQueryBo bo) {
        Page<EptTemplateVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptTemplateVo> queryList(EptTemplateQueryBo bo) {
        Page<EptTemplateVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

	@Override @Transactional(rollbackFor = Exception.class)
	public boolean saveTemplate(EptTemplate bean) {
		// TODO Auto-generated method stub
		bean.setTemplateStatus(TemplateStatus.DRAWN.getVal());
		if(StrUtil.isBlank(bean.getTemplateData()) || StrUtil.equals(bean.getTemplateData(), "{}")) {
			bean.setTemplateStatus(TemplateStatus.NOT.getVal());
		}
		this.save(bean);
		EptTemplate temp = this.baseMapper.selectById(bean.getTemplateId());
		String tempCode = "MB" + StrUtil.fillBefore(String.valueOf(temp.getAutoNum()), '0', 4);
		return this.lambdaUpdate().set(EptTemplate::getTemplateCode, tempCode).eq(EptTemplate::getTemplateId, bean.getTemplateId()).update();
	}

	@Override @Transactional(rollbackFor = Exception.class)
	public boolean updateTemplate(EptTemplateEditBo bo) {
		// TODO Auto-generated method stub
		EptTemplate update = BeanUtil.toBean(bo, EptTemplate.class);
        update.setTemplateStatus(TemplateStatus.DRAWN.getVal());
		if(StrUtil.isBlank(update.getTemplateData()) || StrUtil.equals(update.getTemplateData(), "{}")) {
			//当TemplateData为""或null时数据库会报错
			update.setTemplateData("{}");
			update.setTemplateStatus(TemplateStatus.NOT.getVal());
		}
		iEptPriceTagService.updatePriceTagPhoto(bo.getTagPhotos());
		return this.updateById(update);
	}

}
