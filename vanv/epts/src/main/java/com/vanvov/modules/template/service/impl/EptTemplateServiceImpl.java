package com.vanvov.modules.template.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONPath;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheManage;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateCopyVo;
import com.vanvov.modules.template.vo.EptTemplateVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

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
    private final VanvConfig config;
    private final EptPriceTagMapper priceTagMapper;
    private final RedisCacheService redisCacheService;
    private final IModuleService iModuleService;
    private final IMediaService iMediaService;

    /**
     * 模版 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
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
    @GenParamValue(children = true)
    @Override
    public List<EptTemplateVo> mList(EptTemplateVo vo) {
        if (vo == null) new EptTemplateVo();
        List<EptTemplateVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean editVo(EptTemplateVo vo, Class<EptTemplate> tClass) {
        if (!"0".equals(vo.getMajor())) {
            vo.setRef(null);
        }
        return IEptTemplateService.super.editVo(vo, tClass);
    }

    @Override
    public IPage<EptTemplateVo> templateMarket(EptTemplateVo vo) {
        IPage<EptTemplateVo> page = new Page<>();
        if (vo == null) {
            vo = new EptTemplateVo();
        }
        vo.setDeptId(0L);
        vo.setMajor("0");
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptTemplateVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 多门店参数
     * @param jo 模板数据
     */
    @GenParamValue
    @Override
    public EptTemplate saveTemplate(EptTemplateVo vo, JSONObject jo, Boolean immediately) {
        EptTemplateSubs subs = jo.getObject("stage", EptTemplateSubs.class);
        // 校验模版数据
        if (subs == null) {
            throw new CustomI18nException("template.config.empty");
        }
        // 校验模版尺寸
        if (!StrUtils.isInteger(subs.getResolutionId())) {
            throw new CustomI18nException("template.data.input.size.empty");
        }

        Long id = subs.getId();
        // 新增校验模版名称的唯一性
        if (id == null && lambdaQuery().eq(EptTemplate::getTemplateName, subs.getName()).eq(EptTemplate::getDeptId, vo.getDeptId()).count() > 0) {
            throw new CustomI18nException("form.input.exists", subs.getName());
        } else {
            LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());
            permission(loginUser, id);
        }

        subs.setId(id);

        EptTemplate template = new EptTemplate();
        template.setTemplateId(id == null ? StrUtils.snowId() : id);
        if (id == null) {
            template.setDeptId(vo.getDeptId());
        } else {
            LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptTemplate::getRef, EptTemplate::getShare, EptTemplate::getMajor).eq(EptTemplate::getTemplateId, id);
            EptTemplate tmp = baseMapper.selectOne(wrapper);
            if (tmp != null) {
                template.setShare(tmp.getShare());
                template.setMajor(tmp.getMajor());
                template.setRef(tmp.getRef());
            }
        }
        // 别名集合
        String string = subs.getSubs().stream().map(EptTemplateSubs::getAlias).sorted().collect(Collectors.joining(","));
        template.setAlias(string);
        template.setSplit(subs.getSplit());
        template.setScale(subs.getScale());
        template.setTemplateName(subs.getName());
        template.setTemplateColor(subs.getDeviceColor() == null ? "1" : subs.getDeviceColor());
        template.setResolutionId(Long.valueOf(subs.getResolutionId()));
        template.setTemplateData(jo.toJSONString());

        String picture = iModuleService.multi(subs, new HashMap<>(), t -> iModuleService.bufferImageToURL(config.isOss(), t, VanvConfig.getTemplateImagePath(), VanvConfig.getProfile(), template.getTemplateId(), "png", s -> s));

        template.setImgSrc(picture);
        if (!saveOrUpdate(template)) {
            throw new CustomI18nException("template.data.save.failed");
        }
        RedisCacheManage<EptTemplate> manage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
        // 缓存模板数据
        manage.writeHashCache(id, template.getTemplateData());
        // 是否触发渲染
        if (!Boolean.TRUE.equals(immediately)) {
            log.info("{} 无需即刻渲染", subs.getName());
            return template;
        }
        ModuleConfigure configure = new ModuleConfigure(TriggerType.TEMPLATE_UPDATE, StrUtils.snowId());
        iModuleService.renderBachBySearch(configure, EptPriceTag::getTemplateId, id);
        iMediaService.branch(configure, EptMediaDevice::getTemplateId, id);
        return template;
    }

    private JSONObject vMigrate(String string) {
        JSONObject object = JSONObject.parseObject(string);
        // JSON版本切换
        if (!JSONPath.contains(string, "$.stage.subs") || object.getJSONObject("stage").getJSONArray("subs").isEmpty()) {
            JSONPath.set(object, "$.stage.version", "甲");
            JSONPath.set(object, "$.stage.split", "0");
            List<EptAttribute> attributes = object.getObject("templateList", new TypeReference<>() {
            });
            // 画布
            JSONObject t = object.getJSONObject("stage");
            if (!t.containsKey("resolutionId")) {
                t.put("resolutionId", t.getString("templateResolution"));
            }
            EptTemplateSubs subs = t.toJavaObject(EptTemplateSubs.class);
            subs.setAttributes(attributes == null ? new ArrayList<>() : attributes);
            subs.setAlias("a");

            JSONPath.set(object, "$.stage.subs", List.of(subs));
        }
        return object;
    }

    @Override
    public int invokeCopyTemplate(List<EptTemplate> templates, Long deptId, String rename) {
        int count = 0;
        if (!templates.isEmpty()) {
            RedisCacheManage<EptTemplate> manage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
            for (EptTemplate eptTemplate : templates) {
                JSONObject object = vMigrate(eptTemplate.getTemplateData());
                if (object == null) continue;
                // 设置新ID
                JSONPath.set(object, "$.stage.id", StrUtils.snowId());

                String name = object.getJSONObject("stage").getString("name");
                name = StringUtils.isBlank(rename) ? name : (count > 0 ? (rename + "_" + count) : rename);
                // 设置新名称
                JSONPath.set(object, "$.stage.name", name);

                EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);

                EptTemplate template = new EptTemplate();
                template.setTemplateId(subs.getId());
                template.setDeptId(deptId);
                // 别名集合
                String string = subs.getSubs().stream().map(EptTemplateSubs::getAlias).sorted().collect(Collectors.joining(","));
                template.setAlias(string);
                template.setSplit(subs.getSplit());
                template.setScale(subs.getScale());

                template.setTemplateName(name);
                template.setTemplateColor(subs.getDeviceColor() == null ? "1" : subs.getDeviceColor());
                template.setResolutionId(Long.valueOf(subs.getResolutionId()));
                template.setTemplateData(object.toJSONString());

                String picture = iModuleService.multi(subs, new HashMap<>(), t1 -> iModuleService.bufferImageToURL(config.isOss(), t1, VanvConfig.getTemplateImagePath(), VanvConfig.getProfile(), template.getTemplateId(), "png", s -> s));
                template.setImgSrc(picture);
                if (!save(template)) continue;

                count++;
                // 缓存模板数据
                manage.writeHashCache(template.getTemplateId(), template.getTemplateData());
            }
            return count;
        }
        return count;
    }

    @Override
    public int autoOSS(Long deptId) {
        LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptTemplate::getDeptId, deptId).isNotNull(EptTemplate::getTemplateData);
        List<EptTemplate> templates = baseMapper.selectList(wrapper);
        if (templates == null || templates.isEmpty()) return 0;

        int count = 0;
        for (EptTemplate eptTemplate : templates) {
            JSONObject object = vMigrate(eptTemplate.getTemplateData());
            if (object == null) continue;
            EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);
            String picture = iModuleService.multi(subs, new HashMap<>(), t1 -> iModuleService.bufferImageToURL(config.isOss(), t1, VanvConfig.getTemplateImagePath(), VanvConfig.getProfile(), eptTemplate.getTemplateId(), "png", string -> string));

            LambdaUpdateWrapper<EptTemplate> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(EptTemplate::getTemplateId, eptTemplate.getTemplateId()).set(EptTemplate::getImgSrc, picture);
            if (baseMapper.update(updateWrapper) > 0) count++;
        }

        return count;
    }

    @GenParamValue
    @Override
    public int copyTemplate(EptTemplateCopyVo vo) {
        if (vo == null || vo.getCopyList() == null || vo.getCopyList().isEmpty()) return 0;
        Set<Long> copyList = new HashSet<>(vo.getCopyList());
        // 查询共享模版
        List<EptTemplate> templates = lambdaQuery().select(EptTemplate::getTemplateData).and(wr -> wr.eq(EptTemplate::getShare, "1").or().eq(EptTemplate::getDeptId, 0L).or().isNull(EptTemplate::getDeptId)).eq(copyList.size() == 1, EptTemplate::getTemplateId, copyList.iterator().next()).in(copyList.size() > 1, EptTemplate::getTemplateId, copyList).list();

        return invokeCopyTemplate(templates, vo.getDeptId(), vo.getRename());
    }

    @Override
    public void relations(Long[] id) {
        LambdaQueryWrapper<EptTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptTemplate::getTemplateName, EptTemplate::getTemplateId).eq(id.length == 1, EptTemplate::getTemplateId, id[0]).in(id.length > 1, EptTemplate::getTemplateId, Arrays.asList(id));
        List<EptTemplate> templates = baseMapper.selectList(queryWrapper);
        if (templates == null || templates.isEmpty()) return;
        // 模板
        Map<Long, String> mTemplates = templates.stream().collect(Collectors.toMap(EptTemplate::getTemplateId, EptTemplate::getTemplateName));

        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptPriceTag::getTagCode, EptPriceTag::getTemplateId).eq(id.length == 1, EptPriceTag::getTemplateId, id[0]).in(id.length > 1, EptPriceTag::getTemplateId, Arrays.asList(id));
        List<EptPriceTag> priceTags = priceTagMapper.selectList(wrapper);
        if (priceTags == null || priceTags.isEmpty()) return;
        // 设备
        Map<Long, List<EptPriceTag>> mPriceTags = priceTags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<Long, List<EptPriceTag>> entry : mPriceTags.entrySet()) {
            builder.append(mTemplates.get(entry.getKey())).append("[").append(entry.getValue().stream().map(EptPriceTag::getTagCode).collect(Collectors.joining(","))).append("] ");
        }
        throw new CustomI18nException("data.relations.msg", builder);
    }

    @Override
    public void permission(LoginUser loginUser, Serializable id) {
        List<SFunction<EptTemplate, ?>> params = new ArrayList<>();
        params.add(EptTemplate::getDeptId);
        params.add(EptTemplate::getTemplateName);
        iPermission(loginUser, id, EptTemplate::getTemplateId, t -> new KvObject<>(t.getDeptId(), t.getTemplateName()), params);
    }

    @Override
    public void permissions(LoginUser loginUser, Serializable[] id) {
        List<SFunction<EptTemplate, ?>> params = new ArrayList<>();
        params.add(EptTemplate::getDeptId);
        params.add(EptTemplate::getTemplateName);
        iPermissions(loginUser, id, EptTemplate::getTemplateId, t -> new KvObject<>(t.getDeptId(), t.getTemplateName()), params);
    }
}