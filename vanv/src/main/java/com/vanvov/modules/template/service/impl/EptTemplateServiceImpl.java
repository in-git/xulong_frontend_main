package com.vanvov.modules.template.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.EptCanvas;
import com.vanvov.modules.common.domain.EptTemplateJson;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author vanv
 * @version 1.0
 * @description 模版业务层处理
 * @date 2022-12-23
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {
    private final IModuleService iModuleService;
    private final ScheduledExecutorService executorService;

    /**
     * 模版 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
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
    @GenParamValue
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
    @GenParamValue
    @Override
    public EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo, Boolean immediately) {
        EptTemplateJson value = jo.toJavaObject(EptTemplateJson.class);
        // 判断画板属性
        if (value.getStage() == null) {
            throw new CustomI18nException("template.config.empty");
        }
        // 画布名称校验
        EptCanvas canvas = value.getStage();
        if (StringUtils.isBlank(canvas.getName())) {
            throw new CustomI18nException("template.data.input.name.empty");
        }
        // 画布尺寸校验
        if (!StrUtils.isInteger(canvas.getResolutionId())) {
            throw new CustomI18nException("template.data.input.size.empty");
        }
        Long id = canvas.getId();
        // 新增校验模版名称的唯一性
        if (id == null && lambdaQuery().eq(EptTemplate::getTemplateName, canvas.getName()).eq(EptTemplate::getDeptId, vo.getDeptId()).count() > 0) {
            throw new CustomI18nException("form.input.exists", canvas.getName());
        }
        EptTemplate template = new EptTemplate();
        template.setTemplateId(id == null ? StrUtils.snowId() : id);
        if (id == null) {
            template.setDeptId(vo.getDeptId());
        }
        template.setScale(canvas.getScale());
        template.setTemplateName(canvas.getName());
        template.setTemplateColor(Optional.ofNullable(canvas.getDeviceColor()).orElse("黑白红"));
        template.setResolutionId(Long.valueOf(canvas.getResolutionId()));
        template.setTemplateData(jo.toJSONString());
        //TODO 生成预览,移除前缀
        String picture = iModuleService.render(value, t -> FileUtils.bufferImageToFile(VanvConfig.getTemplateImagePath(), template.getTemplateId(), "png", t, VanvConfig.getProfile()));
        template.setImgSrc(picture);
        if (!saveOrUpdate(template)) {
            throw new CustomI18nException("template.data.save.failed");
        }
        // 缓存模板数据
        iModuleService.writeCacheTemplate(id, template.getTemplateData());
        // 是否触发渲染
        if (!Boolean.TRUE.equals(immediately)) {
            log.info("{} 无需即可渲染", canvas.getName());
            return template;
        }
        // 延迟500ms
        executorService.schedule(() -> {
            // 模版绑定的价签
            List<EptPriceTag> tags = iModuleService.relationTagList(EptPriceTag::getTemplateId, id);
            // 执行下发操作
            iModuleService.renderTemplate(id, tags, null, TriggerType.TEMPLATE_UPDATE);
        }, 500, TimeUnit.MILLISECONDS);
        return template;
    }

    @Override
    public IPage<EptTemplateVo> copyTemplateList(EptTemplateVo vo) {
        vo.setDeptId(vo.getDeptId() == null ? 0L : vo.getDeptId());
        IPage<EptTemplateVo> page = new Page<>();
        page.setCurrent(1);
        page.setSize(Short.MAX_VALUE);
        IPage<EptTemplateVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    @Override
    public int invokeCopyTemplate(List<EptTemplate> templates, Long deptId) {
        int count = 0;
        if (templates.size() > 0) {
            for (EptTemplate eptTemplate : templates) {
                String t = eptTemplate.getTemplateData();
                JSONObject object = JSON.parseObject(t);
                JSONObject stage = object.getJSONObject("stage");
                long tid = StrUtils.snowId();
                stage.put("id", tid);

                object.put("stage", stage);
                EptCanvas canvas = stage.toJavaObject(EptCanvas.class);

                EptTemplate template = new EptTemplate();
                template.setTemplateId(tid);
                template.setDeptId(deptId);
                template.setScale(canvas.getScale());
                template.setTemplateName(canvas.getName());
                template.setTemplateColor(Optional.ofNullable(canvas.getDeviceColor()).orElse("黑白红"));
                template.setResolutionId(Long.valueOf(canvas.getResolutionId()));
                template.setTemplateData(object.toJSONString());
                //TODO 生成预览,移除前缀
                String picture = iModuleService.render(object.toJavaObject(EptTemplateJson.class), t1 -> FileUtils.bufferImageToFile(VanvConfig.getTemplateImagePath(), template.getTemplateId(), "png", t1, VanvConfig.getProfile()));
                template.setImgSrc(picture);
                if (!save(template)) continue;

                count++;
                // 缓存模板数据
                iModuleService.writeCacheTemplate(tid, template.getTemplateData());
            }
            return count;
        }
        return count;
    }

    @GenParamValue
    @Override
    public long copyTemplate(EptTemplateVo vo, Serializable... id) {
        int count = 0;
        if (id == null || id.length == 0) return count;
        List<EptTemplate> templates = lambdaQuery().select(EptTemplate::getTemplateData).eq(id.length == 1, EptTemplate::getTemplateId, id[0]).in(id.length > 1, EptTemplate::getTemplateId, Arrays.asList(id)).list();
        return invokeCopyTemplate(templates, vo.getDeptId());
    }
}