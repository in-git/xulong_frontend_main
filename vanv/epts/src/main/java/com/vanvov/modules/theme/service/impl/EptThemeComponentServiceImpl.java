package com.vanvov.modules.theme.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheManage;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.mapper.EptThemeComponentMapper;
import com.vanvov.modules.theme.service.IEptThemeComponentService;
import com.vanvov.modules.theme.vo.EptThemeComponentVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 主题组件业务层处理
 * @date 2024-05-30
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptThemeComponentServiceImpl extends ServiceImpl<EptThemeComponentMapper, EptThemeComponent> implements IEptThemeComponentService {
    private final VanvConfig config;
    private final RedisCacheService redisCacheService;
    private final IModuleService iModuleService;
    private final IMediaService iMediaService;

    /**
     * 主题组件 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public IPage<EptThemeComponentVo> mListPage(EptThemeComponentVo vo) {
        IPage<EptThemeComponentVo> page = new Page<>();
        if (vo == null) {
            vo = new EptThemeComponentVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptThemeComponentVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public List<EptThemeComponentVo> mList(EptThemeComponentVo vo) {
        if (vo == null) new EptThemeComponentVo();
        List<EptThemeComponentVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @GenParamValue
    @Override
    public EptThemeComponent saveTemplate(EptThemeComponentVo vo, JSONObject jo, Boolean immediately) {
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
        if (id == null && lambdaQuery().eq(EptThemeComponent::getComponentName, subs.getName()).eq(EptThemeComponent::getDeptId, vo.getDeptId()).count() > 0) {
            throw new CustomI18nException("form.input.exists", subs.getName());
        } else {
            LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());
            permission(loginUser, id);
        }

        subs.setId(id);

        EptThemeComponent component = new EptThemeComponent();
        component.setComponentId(id == null ? StrUtils.snowId() : id);
        if (id == null) {
            component.setDeptId(vo.getDeptId());
        } else {
            LambdaQueryWrapper<EptThemeComponent> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptThemeComponent::getRef, EptThemeComponent::getMajor).eq(EptThemeComponent::getComponentId, id);
            EptThemeComponent tmp = baseMapper.selectOne(wrapper);
            if (tmp != null) {
                component.setMajor(tmp.getMajor());
                component.setRef(tmp.getRef());
            }
        }
        component.setScale(subs.getScale());
        component.setComponentName(subs.getName());
        component.setWidth(vo.getWidth());
        component.setHeight(vo.getHeight());
        component.setComponents(jo.toJSONString());

        // 预览图
        String picture = iModuleService.multi(subs, new HashMap<>(), t -> iModuleService.bufferImageToURL(config.isOss(), t, VanvConfig.getTemplateImagePath(), VanvConfig.getProfile(), component.getComponentId(), "png", s -> s));
        component.setImgSrc(picture);
        if (!saveOrUpdate(component)) {
            throw new CustomI18nException("template.data.save.failed");
        }

        // 缓存模板数据
        RedisCacheManage<EptThemeComponent> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_COMPONENT_DATA, redisCacheService);
        cacheManage.writeHashCache(id, component.getComponents());
        // 是否触发渲染
        if (!Boolean.TRUE.equals(immediately)) {
            log.info("{} 无需即刻渲染", subs.getName());
            return component;
        }

        //iMediaService.issued(component);

        return component;
    }
}
