package com.vanvov.modules.priceTag.service.impl;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.PutObjectResult;
import com.aliyun.oss.model.SetObjectAclRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TargetColor;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.http.HttpHelper;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.Relations;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.mqtt.topic.hardware.FlashLight;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.common.vo.DomainShift;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.light.domain.EptQueueLight;
import com.vanvov.modules.light.service.IEptQueueLightService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.CropImageFilter;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageFilter;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层处理
 * @date 2022-12-25
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {
    private final IEptResolutionService iEptResolutionService;

    private final IEptStationService iEptStationService;

    private final IEptTemplateService iEptTemplateService;

    private final IEptGoodsService iEptGoodsService;

    private final IEptQueueLightService iEptQueueLightService;

    private final IModuleService iModuleService;

    private final RedisCacheService redisCacheService;

    private final MqttService mqttService;

    private final IEptStoreService iEptStoreService;

    private final TokenService tokenService;

    private final VanvConfig config;

    private final AliProperties properties;

    /**
     * @param vo 查询参数
     */
    private void invokeGoods(EptPriceTagVo vo) {
        String mType = vo.getMType();
        if (mType != null && (mType.contains("0") || mType.contains("5"))) {
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptGoods::getGoodsId).eq(mType.contains("5"), EptGoods::getBarCode, vo.getKeyword()).or().apply(mType.contains("0"), "instr(goods_name,{0}) > 0", vo.getKeyword());

            List<EptGoods> goods = iEptGoodsService.list(wrapper);
            String[] product = goods.stream().map(EptGoods::getGoodsId).filter(Objects::nonNull).distinct().map(String::valueOf).toArray(String[]::new);
            Map<String, Object> params = vo.getParams();
            params.put("products", product);
            vo.setParams(params);
        }
    }

    /**
     * 价签 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public IPage<EptPriceTagVo> mListPage(EptPriceTagVo vo) {
        IPage<EptPriceTagVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPriceTagVo();
        }
        invokeGoods(vo);
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPriceTagVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public List<EptPriceTagVo> mList(EptPriceTagVo vo) {
        if (vo == null) {
            vo = new EptPriceTagVo();
        }
        invokeGoods(vo);
        List<EptPriceTagVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public boolean addVo(EptPriceTagVo vo, Class<EptPriceTag> eptPriceTagClass) {
        EptResolution r;
        if (StrUtils.isNewCodeRule(vo.getTagCode())) {
            Map<String, EptResolution> mMap = iEptResolutionService.list().stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(t -> String.format("%03d", Integer.parseInt(t.getCode())), t -> t, (v1, v2) -> v1));

            String key = vo.getTagCode().substring(3, 6);
            r = mMap.get(key);
            if (r == null) throw new CustomI18nException("tag.parse.mode.failed", key);
        } else {
            r = iEptResolutionService.getById(vo.getResolutionId());
            if (r == null) throw new CustomI18nException("tag.size.unset", vo.getTagCode());
        }
        // 尺寸
        vo.setResolutionId(r.getResolutionId());
        // 型号
        vo.setTagModel(r.getCode());
        // 颜色
        vo.setTagColor(TargetColor.findColor(r.getColor()));

        return IEptPriceTagService.super.addVo(vo, eptPriceTagClass);
    }

    @Override
    public String preview(JSONObject jo) {
        Long id = jo.getLong("templateId");
        if (id == null) {
            String tagCode = jo.getString("tagCode");
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getResolutionId, EptPriceTag::getTemplateId, EptPriceTag::getDeptId).eq(EptPriceTag::getTagCode, tagCode);
            EptPriceTag tag = baseMapper.selectOne(wrapper);

            if (tag == null || (tag.getTemplateId() == null && tag.getResolutionId() == null)) {
                throw new CustomI18nException("request.param.invalid");
            }
            // 已绑定的模版
            if (tag.getTemplateId() != null) {
                id = tag.getTemplateId();
            } else {
                List<EptTemplate> templates = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().select(EptTemplate::getTemplateId, EptTemplate::getCreateTime).eq(EptTemplate::getResolutionId, tag.getResolutionId()).eq(EptTemplate::getMajor, "0").eq(EptTemplate::getDeptId, tag.getDeptId()));
                id = templates.stream().max(Comparator.comparing(EptTemplate::getCreateTime)).map(EptTemplate::getTemplateId).orElse(null);
            }
        }

        EptTemplateSubs subs = iModuleService.readCacheTemplate(id, t -> t.getObject("stage", EptTemplateSubs.class));
        if (subs == null) {
            throw new CustomI18nException("request.param.invalid");
        }

        Map<String, Long> map = iModuleService.refScreenGoods(jo, false);
        return iModuleService.multi(subs, map, t -> t == null ? "#" : ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG));
    }

    @Override
    public void boundTemplate(HttpServletRequest request, HttpServletResponse resp) {
        try (OutputStream out = resp.getOutputStream()) {
            SysUser sysUser = tokenService.getLoginUser(request).getUser();
            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("tag.batch.bind.file", locale);
            String[] templates = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().eq(EptTemplate::getMajor, "0").eq(EptTemplate::getDeptId, sysUser.getDeptId())).stream().map(EptTemplate::getTemplateName).toArray(String[]::new);
            String[] stations = iEptStationService.list(new LambdaQueryWrapper<EptStation>().eq(EptStation::getDeptId, sysUser.getDeptId())).stream().map(EptStation::getStationNum).toArray(String[]::new);
            // 表头
            List<List<String>> strings = RefUtils.refColumnsList(EptPriceTagVo.class, Relations.class, locale);
            Map<Integer, String[]> map = new HashMap<>();
            map.put(2, templates);
            map.put(4, stations);
            byte[] bytes = EasyExcelUtils.exportExcel(name, strings, map);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(String.format("%s_%s.xlsx", name, RandomStringUtils.randomNumeric(5)), StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e);
        }
    }

    /**
     * @param vo 操作的价签
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bound(EptPriceTagVo vo) {
        Long tagId = vo.getTagId();
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getTagId, tagId);
        EptPriceTag tag = baseMapper.selectOne(wrapper);

        if (tag == null) {
            throw new CustomI18nException("data.queue.empty", tagId);
        }

        JSONArray refs = vo.getRef() == null ? new JSONArray() : vo.getRef();

        if (vo.getGoodsId() != null) {
            Map<String, String> tMap = refs.toJavaList(JSONObject.class).stream().filter(t -> StrUtils.isNotEmpty(t.getString("label"))).collect(Collectors.toMap(t -> t.getString("label").strip(), t -> {
                String value = t.getString("value");
                return value == null ? "" : value;
            }, (v1, v2) -> v1));

            if (!tMap.containsKey("a") && !tMap.containsValue("" + vo.getGoodsId())) {
                JSONObject ref = new JSONObject();
                ref.put("label", "a");
                ref.put("value", "" + vo.getGoodsId());

                refs.add(ref);
            }
        }

        // 更新价签
        LambdaUpdateWrapper<EptPriceTag> uWrapper = new LambdaUpdateWrapper<>();
        uWrapper.set(EptPriceTag::getGoodsId, null).set(EptPriceTag::getRef, refs.toJSONString(JSONWriter.Feature.WriteNullStringAsEmpty)).set(EptPriceTag::getBindingTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, tagId);

        // 未绑定基站,选择当前门店第一个基站
        if (tag.getStationId() == null && vo.getStationId() == null) {
            List<EptStation> stations = iEptStationService.list(new LambdaQueryWrapper<EptStation>().select(EptStation::getStationId, EptStation::getCreateTime).eq(EptStation::getDeptId, tag.getDeptId()));
            Long stationId = stations.stream().max(Comparator.comparing(EptStation::getCreateTime)).map(EptStation::getStationId).orElse(null);
            uWrapper.set(EptPriceTag::getStationId, stationId);
        } else {
            uWrapper.set(vo.getStationId() != null, EptPriceTag::getStationId, vo.getStationId());
        }
        // 未绑定模版
        if (tag.getTemplateId() == null && vo.getTemplateId() == null) {
            List<EptTemplate> templates = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().select(EptTemplate::getTemplateId, EptTemplate::getCreateTime).eq(EptTemplate::getResolutionId, tag.getResolutionId()).eq(EptTemplate::getMajor, "0").eq(EptTemplate::getDeptId, tag.getDeptId()));
            Long templateId = templates.stream().max(Comparator.comparing(EptTemplate::getCreateTime)).map(EptTemplate::getTemplateId).orElse(null);
            uWrapper.set(EptPriceTag::getTemplateId, templateId);
        } else {
            uWrapper.set(vo.getTemplateId() != null, EptPriceTag::getTemplateId, vo.getTemplateId());
        }

        if (!update(uWrapper)) {
            throw new CustomI18nException("tag.goods.bind.failed");
        }
        iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.BIND, StrUtils.snowIdStr()), EptPriceTag::getTagId, tagId);
    }

    @GenParamValue
    @Override
    public void unbound(EptPriceTagVo vo) {
        EptPriceTag priceTag = baseMapper.selectOne(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTagCode, vo.getTagCode()));
        if (priceTag == null) {
            throw new CustomI18nException("tag.unknown.id", vo.getTagCode());
        }

        if (!Objects.equals(vo.getDeptId(), priceTag.getDeptId())) {
            throw new CustomI18nException("sys.no.permission", vo.getTagCode());
        }

        LambdaUpdateWrapper<EptPriceTag> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptPriceTag::getGoodsId, null).set(EptPriceTag::getTemplateId, null).set(EptPriceTag::getStationId, null).set(EptPriceTag::getRef, null).eq(EptPriceTag::getTagId, priceTag.getTagId());

        if (baseMapper.update(wrapper) == 0) {
            throw new CustomI18nException();
        }
    }

    /**
     * @param to           目标
     * @param serializable 数据
     */
    @Override
    public int refModify(Long to, Long[] serializable) {
        if (serializable == null || serializable.length == 0) return 0;
        if (RefUtils.refObject(this, EptPriceTag::getDeptId, to, EptPriceTag::getTagId, serializable, true)) {
            // 解除商品绑定
            RefUtils.refObject(this, EptPriceTag::getGoodsId, null, EptPriceTag::getTagId, serializable);
            // 解除模版绑定
            RefUtils.refObject(this, EptPriceTag::getTemplateId, null, EptPriceTag::getTagId, serializable);
            // 解除基站绑定
            RefUtils.refObject(this, EptPriceTag::getStationId, null, EptPriceTag::getTagId, serializable);
            // 多商品关系解除
            RefUtils.refObject(this, EptPriceTag::getRef, null, EptPriceTag::getTagId, serializable);

            return serializable.length;
        }
        return 0;
    }

    /**
     * @param from 数据来源
     * @param to   目标
     */
    @Override
    public int refModify(Long from, Long to) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getDeptId, from);
        return refModify(to, list(wrapper).stream().map(EptPriceTag::getTagId).toArray(Long[]::new));
    }

    /**
     * @param serializable 转入价签
     */
    @Override
    public int recover(Long[] serializable) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        return refModify(deptId, serializable);
    }

    /**
     * @param from 转出门店ID
     */
    @Override
    public int recover(Long from) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getDeptId, from);
        return recover(list(wrapper).stream().map(EptPriceTag::getTagId).toArray(Long[]::new));
    }

    @Override
    public Map<String, EptResolution> mSizeList() {
        return iEptResolutionService.lambdaQuery().list().stream().collect(Collectors.toMap(t -> t.getDescription() + "(" + t.getWidth() + "x" + t.getHeight() + ")", t -> t));
    }

    /**
     * @param bytes 字节流
     */
    @Override
    public int multi(byte[] bytes, String file) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        final Locale locale = tokenService.getBrowseLocale();
        List<EptPriceTagVo> list = RefUtils.refExcel2Object(EptPriceTagVo.class, Relations.class, bytes, locale);
        // 查询模板
        final Map<String, Long> mTemplate = new HashMap<>();
        // 模版屏数
        final Map<Long, String> mAlias = new HashMap<>();
        // 模版ID
        Long[] templateIds = list.stream().map(EptPriceTagVo::getTemplateId).distinct().toArray(Long[]::new);
        // 模版名称
        String[] templates = list.stream().map(EptPriceTagVo::getTemplateName).filter(Objects::nonNull).distinct().toArray(String[]::new);
        if (templateIds.length > 0 || templates.length > 0) {
            List<EptTemplate> eptTemplates = iEptTemplateService.lambdaQuery().select(EptTemplate::getTemplateId, EptTemplate::getTemplateName, EptTemplate::getAlias).eq(EptTemplate::getMajor, "0")
                    // 查询本门店下的模板
                    .eq(EptTemplate::getDeptId, deptId).and(wr -> wr.eq(templateIds.length == 1, EptTemplate::getTemplateId, templateIds[0]).in(templateIds.length > 1, EptTemplate::getTemplateId, Arrays.asList(templateIds)).or(templates.length > 0, wr1 -> wr1.eq(templates.length == 1, EptTemplate::getTemplateName, templates[0]).in(templates.length > 1, EptTemplate::getTemplateName, Arrays.asList(templates)))).list();
            Map<String, Long> collected = eptTemplates.stream().collect(Collectors.toMap(t -> t.getTemplateName().strip(), EptTemplate::getTemplateId, (v1, v2) -> v1));
            // 所有与名字关联的模版
            mTemplate.putAll(collected);
            // 所有模版屏数
            mAlias.putAll(eptTemplates.stream().collect(Collectors.toMap(EptTemplate::getTemplateId, t -> StrUtils.isBlank(t.getAlias()) ? "a" : t.getAlias(), (v1, v2) -> v1)));
        }

        // 当前门店可用模版ID
        LambdaQueryWrapper<EptTemplate> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptTemplate::getTemplateId).eq(EptTemplate::getDeptId, deptId).last("or dept_id = (select parent_id from ept_store where id = " + deptId + ")");
        Set<Long> collected = iEptTemplateService.list(tWrapper).stream().map(EptTemplate::getTemplateId).collect(Collectors.toSet());

        // 查询基站
        List<EptStation> stations = iEptStationService.lambdaQuery().eq(EptStation::getDeptId, deptId).list();
        Map<String, Long> mStation = stations.stream().collect(Collectors.toMap(EptStation::getStationNum, EptStation::getStationId, (v1, v2) -> v1));
        // 查询商品
        Map<String, Long> mGoods;
        // 共享商品
        Map<String, Long> msGoods;
        String[] goods = list.stream().map(EptPriceTagVo::getBarcode).filter(Objects::nonNull).collect(Collectors.groupingBy(t -> t.contains(",") ? "GROUP" : "ONE")).entrySet().stream().flatMap(t -> {
            if ("ONE".equals(t.getKey())) return t.getValue().stream().filter(StrUtils::isNotBlank);
            return t.getValue().stream().flatMap((Function<String, Stream<String>>) string -> Arrays.stream(string.split(","))).filter(StrUtils::isNotBlank);
        }).distinct().toArray(String[]::new);

        if (goods.length > 0) {
            mGoods = iEptGoodsService.lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku)
                    // 本门店商品
                    .eq(EptGoods::getDeptId, deptId).eq(goods.length == 1, EptGoods::getBarCode, goods[0]).in(goods.length > 1, EptGoods::getBarCode, Arrays.asList(goods)).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1));

            LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptStore::getParentId).eq(EptStore::getId, deptId);
            msGoods = iEptGoodsService.lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku)
                    // 上级层门店商品
                    .eq(EptGoods::getDeptId, iEptStoreService.getOneOpt(wrapper).map(EptStore::getParentId).orElse(0L))
                    // 共享类型
                    .eq(EptGoods::getShare, "1").eq(goods.length == 1, EptGoods::getBarCode, goods[0]).in(goods.length > 1, EptGoods::getBarCode, Arrays.asList(goods)).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1));
        } else {
            mGoods = new HashMap<>();
            msGoods = new HashMap<>();
        }
        // 门店所有价签
        List<EptPriceTag> priceTags = lambdaQuery().select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTemplateId).eq(EptPriceTag::getDeptId, deptId).list();

        Map<String, Long> mTags = priceTags.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, EptPriceTag::getTagId, (v1, v2) -> v1));
        Map<String, Long> mTagsTemplate = priceTags.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.toMap(EptPriceTag::getTagCode, EptPriceTag::getTemplateId, (v1, v2) -> v1));

        Object[] tags = list.parallelStream().filter(t -> mTags.containsKey(t.getTagCode())).map(t -> {
            Long id = mTags.get(t.getTagCode());

            LambdaUpdateWrapper<EptPriceTag> wrapper = new LambdaUpdateWrapper<>();
            Long templateId = t.getTemplateId() == null ? (t.getTemplateName() == null ? null : mTemplate.get(t.getTemplateName().strip())) : (collected.contains(t.getTemplateId()) ? t.getTemplateId() : null);
            // 指定有模版ID但未找到模版,通过模版名称查找
            if (templateId == null && t.getTemplateId() != null && t.getTemplateName() != null) {
                templateId = mTemplate.get(t.getTemplateName().strip());
            }
            // 没有基站使用最新添加的基站
            Long stationId = t.getStationNum() == null ? null : mStation.get(t.getStationNum());
            if (stationId == null && !stations.isEmpty()) {
                stationId = stations.stream().max(Comparator.comparing(EptStation::getCreateTime)).map(EptStation::getStationId).orElse(null);
            }
            wrapper.set(stationId != null, EptPriceTag::getStationId, stationId).set(templateId != null, EptPriceTag::getTemplateId, templateId).set(EptPriceTag::getBindingTime, LocalDateTime.now())
                    // 清除旧版绑定关系
                    .set(EptPriceTag::getGoodsId, null).eq(EptPriceTag::getTagId, id);
            // 多商品绑定
            if (templateId != null || mTagsTemplate.containsKey(t.getTagCode())) {
                // 通过ID查询模版屏数
                Long mTemplateId = mTagsTemplate.get(t.getTagCode());
                String string = mAlias.get(templateId != null ? templateId : mTemplateId);
                if (string == null || string.isEmpty()) {
                    LambdaQueryWrapper<EptTemplate> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.select(EptTemplate::getAlias).eq(EptTemplate::getTemplateId, mTemplateId);
                    string = iEptTemplateService.getOneOpt(queryWrapper).map(t1 -> StrUtils.isBlank(t1.getAlias()) ? "a" : t1.getAlias()).orElse(null);
                }
                if (string != null && !string.isEmpty()) {
                    String[] strings = string.split(",");
                    String[] barcode = t.getBarcode() == null ? new String[0] : t.getBarcode().split(",");

                    List<JSONObject> ref = new ArrayList<>();
                    for (int i = 0; i < strings.length; i++) {
                        String value = "";
                        if (barcode.length > 0 && i < barcode.length) {
                            value = barcode[i];
                        }
                        JSONObject object = new JSONObject();
                        object.put("label", strings[i]);

                        Long goodsId = ("Y".equalsIgnoreCase(t.getShare()) ? msGoods.get(value) : mGoods.get(value));
                        object.put("value", goodsId == null ? null : "" + goodsId);
                        ref.add(object);
                    }
                    wrapper.set(EptPriceTag::getRef, JSON.toJSONString(ref, JSONWriter.Feature.WriteNullStringAsEmpty));
                }
            } else {
                wrapper.set(EptPriceTag::getRef, null);
            }
            return update(wrapper) ? id : null;
        }).filter(Objects::nonNull).distinct().toArray(Object[]::new);

        iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.BIND, StrUtils.snowIdStr()), EptPriceTag::getTagId, tags);

        return tags.length;
    }

    /**
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object warehouse(byte[] bytes, LoginUser user) {
        if (!user.hasAnyRole("admin", "common", "manager")) {
            throw new CustomI18nException("user.access.denied");
        }
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        Locale locale = tokenService.getBrowseLocale();
        final String code = MessageUtils.message(locale, "poi.head.tag.code");
        // 待入库价签
        List<String> strings = list.stream().map(t -> t.get(code)).collect(Collectors.toList());
        // 已存在价签
        Set<String> priceTags = lambdaQuery().select(EptPriceTag::getTagCode).isNotNull(EptPriceTag::getTagCode).list().stream().map(t -> StrUtils.subAfterStr(t.getTagCode().strip(), 10)).collect(Collectors.toSet());
        // 尺寸
        Map<String, EptResolution> mResolution = mSizeList();
        // 型号匹配
        mResolution.putAll(mResolution.values().stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(t -> String.format("%03d", Integer.parseInt(t.getCode())), t -> t, (v1, v2) -> v1)));

        int index = 2, exists = 0, unknown = 0;

        List<JSONObject> objects = new ArrayList<>();
        List<EptPriceTag> tagList = new ArrayList<>();
        for (String string : strings) {

            JSONObject object = new JSONObject();
            object.put("index", index++);

            if (priceTags.contains(StrUtils.subAfterStr(string, 10))) {
                exists++;
                object.put("name", string);
                object.put("msg", MessageUtils.message(locale, "shift.tagCode.exists"));
                objects.add(object);
                continue;
            }
            // 判断尺寸
            if (!StrUtils.isNewCodeRule(string)) {
                unknown++;
                object.put("name", string);
                object.put("msg", MessageUtils.message(locale, "shift.tagCode.invalid"));
                objects.add(object);
                continue;
            }
            String key = string.substring(3, 6);
            EptResolution r = mResolution.get(key);
            if (r == null) continue;

            EptPriceTag priceTag = new EptPriceTag();
            // 标签编号
            priceTag.setTagCode(string);
            // 尺寸
            priceTag.setResolutionId(r.getResolutionId());
            // 型号
            priceTag.setTagModel(r.getCode());
            // 颜色
            priceTag.setTagColor(r.getColor());
            // 标识
            priceTag.setDeptId(0L);

            tagList.add(priceTag);
            // 加入已存储列表
            priceTags.add(StrUtils.subAfterStr(string, 10));
        }

        int sum = 0;
        if (!tagList.isEmpty() && saveBatch(tagList)) {
            sum += tagList.size();
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", strings.size());
        jo.put("suc", sum);
        jo.put("exists", exists);
        jo.put("unknown", unknown);
        jo.put("tips", objects);

        return jo;
    }

    /**
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object shift(byte[] bytes, LoginUser user) {
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        if (list.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 表格数据转换
        Locale locale = tokenService.getBrowseLocale();
        final String code = MessageUtils.message(locale, "poi.head.tag.code");
        final String no = MessageUtils.message(locale, "poi.head.store.no");

        List<DomainShift> maps = list.stream().map(t -> {
            String tagCode = t.get(code);
            String No = t.get(no);

            DomainShift tag = new DomainShift();
            tag.setTagCode(tagCode);
            tag.setStoreNo(No);
            return tag;
        })/*.filter(t -> StringUtils.isNotBlank(t.getTagCode())).filter(t -> StringUtils.isNotBlank(t.getStoreNo()))*/.collect(Collectors.toList());

        // 管理员类型
        final boolean hasAnyRole = user.hasAnyRole("admin", "common", "manager");
        // 允许操作的门店
        Map<String, Long> parents = iEptStoreService.parents(user);
        Map<Long, String> tParents = parents.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (v1, v2) -> v1));
        // 标签ID
        List<EptPriceTag> tagList = lambdaQuery().select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getDeptId).in(EptPriceTag::getTagCode, maps.stream().map(DomainShift::getTagCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet())).list();
        Map<String, Long> tMap = tagList.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, EptPriceTag::getTagId, (v1, v2) -> v1));
        // 标签归属
        Map<String, String> tDept = tagList.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> {
            // 入库状态
            if (t.getDeptId() == null) return "Y";
            String string = tParents.get(t.getDeptId());
            return string == null ? (hasAnyRole ? "Y" : "") : string;
        }, (v1, v2) -> v1));

        // 转移列表
        Map<Long, List<Long>> shift = new HashMap<>();

        int index = 2, unAuths = 0, unknown = 0;
        List<JSONObject> objects = new ArrayList<>();
        for (DomainShift t : maps) {

            JSONObject object = new JSONObject();
            object.put("index", index++);

            if (StringUtils.isBlank(t.getStoreNo())) {
                if (!hasAnyRole) {
                    object.put("msg", MessageUtils.message(locale, "shift.storeNo.null"));
                    objects.add(object);
                    continue;
                }
                // 设置为入库
                t.setStoreNo("Y");
            }

            if (StringUtils.isBlank(t.getTagCode())) {
                object.put("msg", MessageUtils.message(locale, "shift.tagCode.null"));
                objects.add(object);
                continue;
            }

            // 有效标签判断
            if (!tMap.containsKey(t.getTagCode())) {
                unknown++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.tagCode.unknown"));
                objects.add(object);
                continue;
            }
            // 转入目标权限判断
            if (!parents.containsKey(t.getStoreNo())) {
                unAuths++;
                object.put("name", t.getStoreNo());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }
            // 转出目标权限判断
            String string = tDept.get(t.getTagCode());
            if (!parents.containsKey(string)) {
                unAuths++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }
            // 当前价签所在门店ID
            Long id = parents.get(t.getStoreNo());
            List<Long> groups = shift.containsKey(id) ? shift.get(id) : new ArrayList<>();

            groups.add(tMap.get(t.getTagCode()));
            shift.put(id, groups);
        }
        int sum = 0;
        // 执行迁移操作
        for (Map.Entry<Long, List<Long>> entry : shift.entrySet()) {
            sum += refModify(entry.getKey(), entry.getValue().toArray(Long[]::new));
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", maps.size());
        jo.put("suc", sum);
        jo.put("unknown", unknown);
        jo.put("unAuths", unAuths);
        jo.put("tips", objects);

        return jo;
    }

    /**
     * 电量提醒
     *
     * @param tag 价签
     */
    @GenParamValue
    @Override

    public List<Map<String, Object>> powerState(EptPriceTag tag) {
        List<EptPriceTag> list = lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStatus, EptPriceTag::getPower, EptPriceTag::getLastOnlineTime).eq(EptPriceTag::getDeptId, tag.getDeptId()).list();
        return list.stream().peek(t -> t.setSoc(computeSoc(t.getSoc(), t.getTagId()))).filter(t -> t.getSoc() < 30).map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("tagCode", t.getTagCode());
            m.put("power", t.getSoc());
            m.put("status", t.getStatus());
            m.put("lastOnlineTime", t.getLastOnlineTime());
            return m;
        }).collect(Collectors.toList());
    }

    /**
     * @param color 颜色
     * @param times 次数
     * @param tags  价签
     */
    @Override
    public int light(int color, int times, EptPriceTag[] tags) {
        // 基站
        Map<Long, String> mStation = iEptStationService.lambdaQuery().eq(tags.length == 1, EptStation::getStationId, tags[0].getStationId()).in(tags.length > 1, EptStation::getStationId, Arrays.stream(tags).map(EptPriceTag::getStationId).collect(Collectors.toSet())).list().stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        if (mStation.isEmpty()) {
            throw new CustomI18nException("tag.gateway.not.found", Arrays.stream(tags).map(EptPriceTag::getTagCode).collect(Collectors.toList()));
        }
        // 所有已发送队列
        List<Long> queues = new ArrayList<>();
        int count = 0;
        String prefix = RedisKey.PRICE_TAG_SN_INCREMENT;
        for (EptPriceTag t : tags) {
            String num = mStation.get(t.getStationId());

            FlashLight light = new FlashLight(t.getTagCode());
            light.setStationNum(num);
            light.setQueueId(StrUtils.snowIdStr());
            light.setColorLight(color);
            light.setFlashTimes(times);
            light.setPacketSn(StrUtils.uByteNumber(prefix, t.getTagCode()));

            if (iEptStationService.isNewProto(num)) {
                redisCacheService.publish(num, RedisKey.GROUP_SEND_LIGHT, light);
                count++;
                continue;
            }

            EptQueueLight queueLight = new EptQueueLight();
            queueLight.setQueueId(Long.parseLong(light.getQueueId()));
            queueLight.setTagCode(t.getTagCode());
            queueLight.setStationNum(num);
            queueLight.setLightTimes(times);
            queueLight.setSendTime(new Date());
            queueLight.setRetryTimes(0);
            queueLight.setStatus(QueueStatus.READY);
            queueLight.setDeptId(t.getDeptId());
            // 闪灯记录
            iEptQueueLightService.save(queueLight);

            log.info("主题：{}  内容:{}", light.sendAddr(), JSON.toJSONString(light, JSONWriter.Feature.NotWriteDefaultValue));
            if (mqttService.send(light.sendAddr(), JSON.toJSONBytes(light))) {
                queues.add(queueLight.getQueueId());
                count++;
            }
        }

        if (!queues.isEmpty()) {
            LambdaUpdateWrapper<EptQueueLight> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptQueueLight::getStatus, QueueStatus.UPDATING).eq(queues.size() == 1, EptQueueLight::getQueueId, queues.get(0)).in(queues.size() > 1, EptQueueLight::getQueueId, queues);
            iEptQueueLightService.update(wrapper);
        }
        return count;
    }

    @Override
    public void permission(LoginUser loginUser, Long id) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getTagCode, EptPriceTag::getDeptId).eq(EptPriceTag::getTagId, id);
            EptPriceTag priceTag = getOne(wrapper);
            if (priceTag != null) {
                SysUser sysUser = loginUser.getUser();
                if (priceTag.getDeptId() == null || !(priceTag.getDeptId().equals(sysUser.getDeptId()))) {
                    throw new CustomI18nException("sys.no.permission", priceTag.getTagCode());
                }
            }
        }
    }

    @Override
    public void permissions(LoginUser loginUser, Long[] id) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            Long deptId = loginUser.getUser().getDeptId();
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            // 共享商品
            wrapper.select(EptPriceTag::getTagCode, EptPriceTag::getDeptId).eq(id.length == 1, EptPriceTag::getTagId, id[0]).in(id.length > 1, EptPriceTag::getTagId, Arrays.asList(id));

            List<EptPriceTag> priceTags = list(wrapper);
            Set<String> strings = priceTags.stream().filter(t -> t.getDeptId() == null || !(t.getDeptId().equals(deptId))).map(EptPriceTag::getTagCode).collect(Collectors.toSet());

            if (!strings.isEmpty()) {
                throw new CustomI18nException("sys.no.permission", strings);
            }
        }
    }

    @Override
    public List<EptPriceTagVo> refResultMap(Long deptId, List<EptPriceTagVo> list, boolean comma) {
        if (list == null || list.isEmpty()) return list;
        // 门店
        Long[] array = list.stream().map(EptPriceTagVo::getDeptId).filter(Objects::nonNull).distinct().toArray(Long[]::new);
        Map<Long, String> markets = new HashMap<>();
        if (array.length > 0) {
            LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptStore::getId, EptStore::getStoreName, EptStore::getStoreNo).eq(array.length == 1, EptStore::getId, array[0]).in(array.length > 1, EptStore::getId, Arrays.asList(array));
            Map<Long, String> collect = iEptStoreService.list(wrapper).stream().collect(Collectors.toMap(EptStore::getId, EptStore::getStoreName));
            markets.putAll(collect);
        }
        // 尺寸
        Map<Long, EptResolution> rMap = iEptResolutionService.list().stream().collect(Collectors.toMap(EptResolution::getResolutionId, t -> t));
        // 基站
        LambdaQueryWrapper<EptStation> sWrapper = new LambdaQueryWrapper<>();
        sWrapper.select(EptStation::getStationName, EptStation::getStationNum, EptStation::getStationId).eq(EptStation::getDeptId, deptId).isNotNull(EptStation::getStationId);
        Map<Long, EptStation> sMap = iEptStationService.list(sWrapper).stream().collect(Collectors.toMap(EptStation::getStationId, t -> t));

        // 模版
        LambdaQueryWrapper<EptTemplate> templateWrapper = new LambdaQueryWrapper<>();
        templateWrapper.select(EptTemplate::getTemplateName, EptTemplate::getTemplateId).eq(EptTemplate::getDeptId, deptId).eq(EptTemplate::getMajor, "0").isNotNull(EptTemplate::getTemplateId).or().apply("dept_id = (select parent_id from ept_store where id = {0}) and share = '1'", deptId);
        Map<Long, String> templates = iEptTemplateService.list(templateWrapper).stream().collect(Collectors.toMap(EptTemplate::getTemplateId, EptTemplate::getTemplateName));
        // 商品
        LambdaQueryWrapper<EptGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.select(EptGoods::getGoodsName, EptGoods::getSku, EptGoods::getBarCode, EptGoods::getGoodsId, EptGoods::getShare, EptGoods::getDeptId).eq(EptGoods::getDeptId, deptId).isNotNull(EptGoods::getGoodsId).or().apply("dept_id = (select parent_id from ept_store where id = {0}) and share = '1'", deptId);
        Map<Long, EptGoods> tMap = iEptGoodsService.list(goodsWrapper).stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t));

        return list.stream().map(t -> {
            // 电压转换电量百分比
            int soc = computeSoc(t.getSoc(), t.getTagId());
            t.setSoc(soc);
            // 更新标识
            t.setUpgraded(upgraded(t.getFwVersion(), t.getFwTarget()) ? "Upgraded" : "Upgrading");
            // 门店
            t.setStoreName(markets.get(t.getDeptId()));
            // 尺寸
            EptResolution resolution = rMap.get(t.getResolutionId());
            if (resolution != null) {
                t.setResolutionWidth(resolution.getWidth());
                t.setResolutionHeight(resolution.getHeight());
                t.setResolutionDesc(resolution.getDescription());
            }
            // 基站
            EptStation station = sMap.get(t.getStationId());
            if (station != null) {
                t.setStationNum(station.getStationNum());
                t.setStationName(station.getStationName());
            }
            // 模版
            t.setTemplateName(templates.get(t.getTemplateId()));
            // 处理商品绑定
            JSONArray tRef = t.getRef();
            if (tRef == null || tRef.isEmpty()) {
                // 处理旧版商品绑定关系
                t.setRef(JSONArray.parse("[{\"label\":\"a\",\"value\":" + t.getGoodsId() + "}]"));
                EptGoods value = tMap.get(t.getGoodsId());
                if (value == null) return t;

                t.setBarcode(value.getBarCode() == null ? "" : value.getBarCode());
                t.setGoodsName(value.getGoodsName() == null ? "" : value.getGoodsName());
                t.setShare("0".equals(value.getShare()) ? "" : "Y");
                return t;
            }
            // 多商品绑定
            List<JSONObject> objects = t.getRef().toJavaList(JSONObject.class).stream().sorted(Comparator.comparing(object -> object.getString("label"))).collect(Collectors.toList());
            // 商品名称
            List<String> names = new ArrayList<>();
            // 条形码
            List<String> barcode = new ArrayList<>();
            // 共享标识
            boolean share = true;
            // 无效商品
            int empty = 0;
            for (JSONObject object : objects) {
                EptGoods value = tMap.get(object.getLong("value"));
                if (value == null) {
                    names.add("");
                    barcode.add("");
                    empty++;
                    continue;
                }
                names.add(value.getGoodsName() == null ? "" : value.getGoodsName().strip());
                barcode.add(value.getBarCode() == null ? "" : value.getBarCode().strip());
                if (share && ("0".equals(value.getShare()) || value.getDeptId().equals(deptId))) {
                    share = false;
                }
            }

            if (comma) {
                names = names.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
                barcode = barcode.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());

                t.setGoodsName(names.stream().anyMatch(StringUtils::isNotBlank) ? String.join(",", names) : null);
                t.setBarcode(barcode.stream().anyMatch(StringUtils::isNotBlank) ? String.join(",", barcode) : null);
            } else {
                t.setGoodsName(String.join(",", names));
                t.setBarcode(String.join(",", barcode));
            }

            t.setShare((objects.size() != empty && share) ? "Y" : "");
            return t;
        }).collect(Collectors.toList());
    }

    @Override
    public List<EptPriceTagVo> refResultMap(Long deptId, List<EptPriceTagVo> list) {
        return refResultMap(deptId, list, false);
    }

    @Override
    public void lcdUpdate(String id, Integer nLast, JSONObject data, Consumer<Integer> func) {
        // 设置LCD为在线状态
        LambdaUpdateWrapper<EptPriceTag> uWrapper = new LambdaUpdateWrapper<>();
        uWrapper.set(EptPriceTag::getStatus, OnlineStatus.ON_LINE).set(EptPriceTag::getLastOnlineTime, LocalDateTime.now()).eq(EptPriceTag::getTagCode, id);
        if (baseMapper.update(uWrapper) > 0) {
            // 当前价签版本与上报版本不一致
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getTemplateId, EptPriceTag::getImgSrc, EptPriceTag::getNLast, EptPriceTag::getRef).eq(EptPriceTag::getTagCode, id);
            EptPriceTag object = baseMapper.selectOne(wrapper);
            // 没有查询出对应的价签
            if (object == null) {
                log.info("Not found priceTag: {}", id);
                return;
            }
            // 已经是最后版本的数据
            if (object.getNLast().equals(nLast)) {
                log.debug("This is the last version: {} => {}", id, nLast);
                return;
            }
            // 模版数据
            EptTemplateSubs subs = iModuleService.readCacheTemplate(object.getTemplateId(), t -> t.getObject("stage", EptTemplateSubs.class));
            // 处理视频
            List<EptAttribute> attributes = (subs.getAttributes() == null || subs.getAttributes().isEmpty()) ? (subs.getSubs().get(0).getAttributes()) : subs.getAttributes();
            EptAttribute attr = attributes.stream().filter(t -> "video".equals(t.getType()) || "d-video".equals(t.getType())).findFirst().orElse(null);
            // 动态视频
            if (attr != null && "d-video".equals(attr.getType())) {
                Object[] values = object.getRef().toJavaList(JSONObject.class).stream().map(t -> t.getLong("value")).toArray(Long[]::new);
                LambdaQueryWrapper<EptGoods> tWrapper = new LambdaQueryWrapper<>();
                tWrapper.select(EptGoods::getGoodsVideo).isNotNull(EptGoods::getGoodsVideo).eq(values.length == 1, EptGoods::getGoodsId, values[0]).in(values.length > 1, EptGoods::getGoodsId, values);
                String string = iEptGoodsService.list(tWrapper).stream().map(EptGoods::getGoodsVideo).collect(Collectors.joining("#"));
                attr.setImg(string);
            }
            //图片数据
            JSONObject picture = new JSONObject();
            // 背景图高度
            int bgHeight = subs.getHeight();
            // 背景图纵轴偏移量
            int offsetY = 0;
            // 背景图
            String iUrl = StrUtils.isURL(object.getImgSrc()) ? object.getImgSrc() : VanvConfig.getHttpPre() + object.getImgSrc();
            // 仅有背景图
            if (attr == null && iUrl != null && !iUrl.isEmpty()) {
                // MD5计算
                try {
                    picture.put("PictureUrl", iUrl.replace("https", "http"));
                    picture.put("PictureName", iUrl.substring(iUrl.lastIndexOf("/") + 1));
                    picture.put("PictureMD5", HttpHelper.remoteFile(iUrl, DigestUtils::md5Hex));
                } catch (RuntimeException e) {
                    log.error("Not found image: {}", iUrl, e);
                }
            } else if (attr != null) {
                JSONObject video = new JSONObject();
                video.put("X", attr.getX());
                video.put("Y", attr.getY());
                video.put("Width", attr.getWidth());
                video.put("Height", attr.getHeight());

                // 多个视频地址
                String[] strings = (attr.getImg() == null ? "" : attr.getImg()).split("#");

                JSONArray videoList = new JSONArray();
                int i = 1;
                for (String string : strings) {
                    // 无效URL
                    if (!StrUtils.isURL(string)) continue;
                    // 视频名称
                    int index = string.lastIndexOf("/") + 1;
                    String vName = string.substring(index);
                    // 提取名称
                    Matcher matcher = Pattern.compile(".+(?=\\.[a-zA-Z0-9]+$)").matcher(vName);
                    if (!(vName.endsWith(".mp4") || vName.endsWith(".MP4"))) {
                        if (matcher.find()) {
                            // 名称&格式
                            vName = matcher.group() + ".mp4";
                            // 路径
                            string = string.substring(0, index) + vName;
                        }
                    }
                    try {
                        JSONObject t = new JSONObject();
                        t.put("VideoNo", i++);
                        t.put("VideoUrl", string.replace("https", "http"));
                        t.put("VideoName", vName);
                        // MD5计算
                        t.put("VideoMD5", HttpHelper.remoteFile(string, DigestUtils::md5Hex));

                        videoList.add(t);
                    } catch (RuntimeException e) {
                        log.error("Not found video: {}", string, e);
                    }
                }
                video.put("VideoList", videoList);
                data.put("LabelVideo", video);

                //背景移除屏幕外
                if (attr.getY() == 0 && attr.getHeight() >= subs.getHeight()) {
                    offsetY = subs.getHeight();
                } else {
                    // 组件距离顶部
                    int top = attr.getY();
                    // 组件距离底部
                    int bottom = subs.getHeight() - (attr.getY() + attr.getHeight());
                    try {
                        boolean cropTop = top > bottom;
                        int y1 = cropTop ? 0 : attr.getY() + attr.getHeight();
                        int y2 = cropTop ? attr.getY() : subs.getHeight();
                        // 读取背景图
                        byte[] bytes = HttpHelper.remoteFile(iUrl, t -> t);
                        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
                        // 裁剪
                        ImageFilter cropFilter = new CropImageFilter(0, y1, image.getWidth(), y2 - y1);
                        // 使用裁剪下的部门创建一张图片
                        Image img = Toolkit.getDefaultToolkit().createImage(new FilteredImageSource(image.getSource(), cropFilter));
                        BufferedImage cache = new BufferedImage(image.getWidth(), y2 - y1, BufferedImage.TYPE_INT_RGB);
                        // 用图像的画笔画出图像
                        Graphics g = cache.getGraphics();
                        g.drawImage(img, 0, 0, null);
                        g.dispose();

                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        ImageIO.write(cache, "jpeg", out);

                        offsetY = y1;
                        bgHeight = y2 - y1;
                        // 裁剪图
                        int index = iUrl.lastIndexOf("/") + 1;
                        // 裁剪后的名称
                        String iName = "CROP_" + iUrl.substring(index);

                        if (!config.isOss()) {
                            try (FileOutputStream outputStream = new FileOutputStream(VanvConfig.getTemplateTagPath() + "/" + iName)) {
                                outputStream.write(out.toByteArray());
                            }
                        } else {
                            // 相对路径
                            String relativePath = FileUtils.relativePath(VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());
                            // 云存储
                            OSS oss = SpringUtils.getBean("aliOss");
                            // 云存储配置
                            String bucket = properties.getBucket();
                            String objectName = (relativePath + "/" + iName).replaceFirst("/", "");
                            PutObjectResult cropImage = oss.putObject(bucket, objectName, new ByteArrayInputStream(out.toByteArray()));
                            log.debug("==> {}", cropImage);
                            SetObjectAclRequest request = new SetObjectAclRequest(bucket, objectName, CannedAccessControlList.PublicRead);
                            oss.setObjectAcl(request);
                        }

                        String pictureUrl = iUrl.substring(0, index) + iName;
                        String pictureMD5 = DigestUtils.md5Hex(out.toByteArray());

                        picture.put("PictureUrl", pictureUrl.replace("https", "http"));
                        picture.put("PictureName", iName);
                        picture.put("PictureMD5", pictureMD5);
                    } catch (IOException ignored) {
                        log.warn("Not found image: {}", iUrl);
                    }
                }
            }
            picture.put("X", 0);
            picture.put("Y", offsetY);
            picture.put("Width", subs.getWidth());
            picture.put("Height", bgHeight);

            data.put("LabelPicture", picture);
            data.put("Nlast", object.getNLast());

            log.info("{}", data.toJSONString(JSONWriter.Feature.NotWriteEmptyArray));
            func.accept(nLast);
        }
    }
}