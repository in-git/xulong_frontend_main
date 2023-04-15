package com.vanvov.modules.template.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {
    private final IModuleService iModuleService;

    private final RedisCacheService redisCacheService;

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
        EptCanvas canvas = value.getStage();
        if (canvas == null) {
            throw new CustomException("canvas config not be null");
        }
        if (StringUtils.isBlank(canvas.getName())) {
            throw new CustomException("please input the template name");
        }
        if (!StrUtils.isInteger(canvas.getResolutionId())) {
            throw new CustomException("please input the template resolution");
        }
        // 模板ID
        Long id = canvas.getId();
        // 新增并且名称已存在
        if (id == null && lambdaQuery().eq(EptTemplate::getTemplateName, canvas.getName()).count() > 0) {
            throw new CustomI18nException("input.exists.data", canvas.getName());
        }
        EptTemplate template = new EptTemplate();
        template.setTemplateId(id == null ? StrUtils.snowId() : id);
        template.setDeptId(vo.getDeptId());
        template.setScale(canvas.getScale());
        template.setTemplateName(canvas.getName());
        template.setTemplateColor(Optional.ofNullable(canvas.getDeviceColor()).orElse("黑白红"));
        template.setTemplateResolution(Long.valueOf(canvas.getResolutionId()));
        template.setTemplateData(jo.toJSONString());
        // 渲染模板
        List<EptTemplateBytes> templateBytes = iModuleService.renderTemplate(value, t -> t);
        String picture;
        //TODO 生成预览
        if ("0".equals(canvas.getType())) {
            picture = iModuleService.bitEffect(templateBytes, canvas.getDeviceColor(), canvas.getWidth(), canvas.getHeight(), t -> VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + FileUtils.bufferImageToFile(VanvConfig.getTemplateImagePath(), template.getTemplateId(), "png", t, VanvConfig.getProfile()));
        } else {
            picture = iModuleService.rgbEffect(templateBytes, canvas.getWidth(), canvas.getHeight(), t -> VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + FileUtils.bufferImageToFile(VanvConfig.getTemplateImagePath(), template.getTemplateId(), ImageDrawUtils.IMAGE_JPEG_FORMAT, t, VanvConfig.getProfile()));
        }
        template.setImgSrc(picture);
        if (!saveOrUpdate(template)) {
            throw new CustomException("template opera fail");
        }
        // 模板数据
        redisCacheService.setObjectCache(RedisKey.TEMPLATE_CACHE + id, jo);
        // 公共渲染部分
        List<EptTemplateBytes> eptTemplateBytes = templateBytes.stream().filter(t -> !t.getType().contains("d-")).collect(Collectors.toList());
        // 动态元素
        List<EptAttribute> attributes = Optional.ofNullable(value.getAttributes()).map(t -> t.stream().filter(t1 -> t1.getType().contains("d-")).collect(Collectors.toList())).orElse(Collections.emptyList());
        EptRenderCache renderCache = new EptRenderCache(eptTemplateBytes, attributes, canvas.getWidth(), canvas.getHeight(), canvas.getDeviceColor(), template.getTemplateResolution());
        // 通过模版查找待渲染的价签
        List<EptPriceTag> tags = iModuleService.relationTagList(EptPriceTag::getTemplateId, id);
        Map<Long, Map<String, Object>> goodsList = iModuleService.relationGoodsList(tags);
        //TODO 下发或设置更新状态
        if ("0".equals(canvas.getType())) {
            iModuleService.renderQueue(renderCache, tags, goodsList);
        } else {
            iModuleService.rgbTagUpgrade(renderCache, tags, goodsList);
        }
        return template;
    }
}