package com.vanvov.modules.priceTag.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.template.vo.TagPhotoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 价签管理Service业务层处理
 *
 * @author vanv
 * @date 2021-10-12
 */
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {

	@Autowired
	private IEptSendQueueService iEptSendQueueService;
	@Autowired
	private ServerConfig serverConfig;
	
    @Override
    public TableDataInfo<EptPriceTagVo> queryPageList(EptPriceTagQueryBo bo) {
        Page<EptPriceTagVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptPriceTagVo> queryList(EptPriceTagQueryBo bo) {
        Page<EptPriceTagVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

	@Override
	public boolean verifyTagCode(Long tagId, String tagCode) {
		// TODO Auto-generated method stub
		LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getTagCode, tagCode);
        wrapper.ne((tagId != null && tagId > 0), EptPriceTag::getTagId, tagId);
        Integer count = baseMapper.selectCount(wrapper);
        return count > 0;
	}

	@Override
	public String importTags(List<EptPriceTagImportVo> tagsList, boolean updateSupport, String operName) {
		// TODO Auto-generated method stub
		if(CollUtil.isEmpty(tagsList)) {
			throw new CustomException("导入价签数据不能为空！");
		}
        int rowNum = 1;
		int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EptPriceTagImportVo tag : tagsList) {
            ++rowNum;
            if(tag == null || StrUtil.isBlank(tag.getTagCode()) || StrUtil.isBlank(tag.getTagColor()) || StrUtil.isBlank(tag.getTagResolution())){
                throw new CustomException("导入失败<br/>第"+rowNum+"行数据存在空值，请检查导入的数据或导入模板是否正确");
            }
            try {
                // 验证是否存在这个商品
            	LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(EptPriceTag::getTagCode, tag.getTagCode());
                EptPriceTag eptPriceTag = baseMapper.selectOne(wrapper);
                if (Validator.isNull(eptPriceTag)) {
                	EptPriceTag ptag = BeanUtil.toBean(tag, EptPriceTag.class);
                	ptag.setCreateBy(operName);
                	baseMapper.insert(ptag);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、价签 " + tag.getTagCode() + " 导入成功");
                } else if (updateSupport) {
                	EptPriceTag ptag = BeanUtil.toBean(tag, EptPriceTag.class);
                	ptag.setUpdateBy(operName);
                	ptag.setTagId(ptag.getTagId());
                    baseMapper.updateById(ptag);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、价签 " + tag.getTagCode() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、价签 " + tag.getTagCode() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、价签 " + tag.getTagCode() + " 导入失败：";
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

	@Override @Transactional(rollbackFor = Exception.class)
	public boolean updatePriceTag(EptPriceTagEditBo bo){
        System.out.println("------update price");
		// TODO Auto-generated method stub
		EptPriceTag update = BeanUtil.toBean(bo, EptPriceTag.class);
        if(bo.isBindGoods()){
            update.setBindingTime(new Date());
            //处理图片
            // 上传文件路径
            String filePath = VanvConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName;
			try {
                String host = "http://http://192.168.0.31:9030/epts-api"; //169.254.109.254:9020
				fileName = FileUploadUtils.uploadBase64(filePath, bo.getTagPhoto(), host);

                System.out.println(serverConfig.getUrl());
                if(StrUtil.isNotBlank(fileName)) {
		            update.setTagPhoto(fileName);
				}
			} catch (IOException e) {
				// TODO Auto-generated catch block
				throw new CustomException(e.getMessage(), e);
			}
        }
        boolean bool = this.updateById(update);
        iEptSendQueueService.saveSendQueue(update.getTagId(), update.getGoodsId());
		return bool;
	}

	@Override
	public boolean updatePriceTagPhoto(List<TagPhotoVo> tagPhotos) {
		// TODO Auto-generated method stub
		if(CollUtil.isNotEmpty(tagPhotos)) {
			String filePath = VanvConfig.getUploadPath();
			for(TagPhotoVo vo : tagPhotos) {
	            // 上传并返回新文件名称
	            String fileName;

				try {

					fileName = FileUploadUtils.uploadBase64(filePath, vo.getTagPhoto(), serverConfig.getUrl());
					if(StrUtil.isNotBlank(fileName)) {
						this.lambdaUpdate().set(EptPriceTag::getTagPhoto, fileName).eq(EptPriceTag::getTagId, vo.getTagId()).update();
						iEptSendQueueService.saveSendQueue(vo.getTagId(), vo.getGoodsId());
					}
				} catch (IOException e) {
					throw new CustomException(e.getMessage(), e);
				}
			}
		}
		return true;
	}

}
