package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.annotation.*;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.ReflectExcelUtils;
import com.vanvov.modules.common.vo.ShiftModel;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptGoodsRef;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptTagGoodsRefMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.priceTag.vo.EptTagLight;
import com.vanvov.modules.priceTag.vo.EptTagRefGoods;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.system.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签控制器
 * @date 2022-12-25
 */
@Slf4j
@Api(value = "价签控制器", tags = {"价签管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/priceTag/priceTag")
public class EptPriceTagController {
    private final IEptPriceTagService iEptPriceTagService;

    private final IEptStationService iEptStationService;

    private final IEptTemplateService iEptTemplateService;

    private final IEptGoodsService iEptGoodsService;

    private final EptTagGoodsRefMapper tagGoodsRefMapper;

    private final IModuleService iModuleService;

    private final TokenService tokenService;

    /**
     * 查询价签
     */
    @ApiOperation("查询价签")
    @TimeZone
    @ResourceURL
    @PreAuthorize("hasAuthority('priceTag:priceTag:list')")
    @GetMapping("/list")
    public Object list(EptPriceTagVo param) {
        IPage<EptPriceTagVo> iPage = iEptPriceTagService.mListPage(param);
        iPage.setRecords(iPage.getRecords().stream().peek(t -> {
            t.setSoc(iEptPriceTagService.computeSoc(t.getSoc(), t.getTagId()));
            boolean isUpgraded = iEptPriceTagService.upgraded(t.getFwTarget(), t.getFwVersion());
            t.setUpgraded(isUpgraded ? "Upgraded" : "Upgrading");

            LambdaQueryWrapper<EptGoodsRef> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EptGoodsRef::getTagId, t.getTagId());
            List<EptTagRefGoods> goodsRefs = tagGoodsRefMapper.selectList(wrapper).stream().map(t1 -> {
                EptTagRefGoods ref = new EptTagRefGoods();
                ref.setLabel(t1.getAlias());
                ref.setValue(t1.getGoodsRefId());
                return ref;
            }).collect(Collectors.toList());

            if (t.getGoodsId() != null) {
                Set<Long> collected = goodsRefs.stream().map(EptTagRefGoods::getValue).collect(Collectors.toSet());
                if (!collected.contains(t.getGoodsId())) {
                    EptTagRefGoods ref = new EptTagRefGoods();
                    ref.setLabel("a");
                    ref.setValue(t.getGoodsId());

                    goodsRefs.add(ref);
                }
            }

            t.setRefGoods(goodsRefs);

        }).collect(Collectors.toList()));
        return iPage;
    }

    /**
     * 导出价签
     */
    @ApiOperation("导出价签")
    @PreAuthorize("hasAuthority('priceTag:priceTag:export')")
    @GetMapping("/export")
    public void export(HttpServletResponse resp, EptPriceTagVo param) {
        List<EptPriceTagVo> list = iEptPriceTagService.mList(param);
        try (OutputStream out = resp.getOutputStream()) {
            Class<EptPriceTagVo> tClass = ReflectExcelUtils.reflectField(EptPriceTagVo.class);
            ReflectExcelUtils.makeFieldValue(tClass, list);
            byte[] bytes = EasyExcelUtils.exportExcel(list, tClass, "Sheet", null);

            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("filename.tag.export", locale);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 导出价签设备清单
     */
    @ApiOperation("价签清单导出")
    @PreAuthorize("hasAuthority('priceTag:priceTag:export')")
    @GetMapping("/manifest")
    public void manifest(HttpServletResponse resp, EptPriceTagVo param) {
        Locale locale = tokenService.getBrowseLocale();
        // 表头
        List<List<String>> heads = RefUtils.refColumnsList(EptPriceTagVo.class, Manifest.class, locale);
        // 数据项
        List<List<String>> values = RefUtils.refAnnotData(EptPriceTagVo.class, Manifest.class, field -> field.getAnnotation(Manifest.class).value(), iEptPriceTagService.mList(param));
        try (OutputStream out = resp.getOutputStream()) {
            byte[] bytes = EasyExcelUtils.exportExcel(heads, values);

            String name = MessageUtils.message("filename.tag.manifest", locale);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    @ApiOperation("价签绑定关系")
    @PreAuthorize("hasAuthority('priceTag:priceTag:export')")
    @GetMapping("relations")
    public void relations(HttpServletResponse resp, EptPriceTagVo param) {
        Locale locale = tokenService.getBrowseLocale();
        // 表头
        List<List<String>> heads = RefUtils.refColumnsList(EptPriceTagVo.class, Relations.class, locale);
        // 数据项
        List<List<String>> values = RefUtils.refAnnotData(EptPriceTagVo.class, Relations.class, field -> field.getAnnotation(Relations.class).value(), iEptPriceTagService.mList(param));
        try (OutputStream out = resp.getOutputStream()) {
            byte[] bytes = EasyExcelUtils.exportExcel(heads, values);

            String name = MessageUtils.message("filename.tag.relations", locale);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取价签详细信息
     */
    @ResourceURL
    @ApiOperation("获取价签详细信息")
    @PreAuthorize("hasAuthority('priceTag:priceTag:query')")
    @GetMapping("/{tagId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("tagId") Long tagId) {
        EptPriceTag obj = iEptPriceTagService.getById(tagId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", tagId);
        }
        return obj;
    }

    /**
     * 新增价签
     */
    @ResourceURL
    @GenParamValue
    @ApiOperation("新增价签")
    @PreAuthorize("hasAuthority('priceTag:priceTag:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptPriceTagVo vo) {
        if (!iEptPriceTagService.addVo(vo, EptPriceTag.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改价签
     */
    @ApiOperation("修改价签")
    @PreAuthorize("hasAuthority('priceTag:priceTag:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptPriceTagVo vo) {
        iEptPriceTagService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), vo.getTagId());
        if (!iEptPriceTagService.editVo(vo, EptPriceTag.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除价签
     */
    @ApiOperation("删除价签")
    @PreAuthorize("hasAuthority('priceTag:priceTag:remove')")
    @DeleteMapping("/{tagIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] tagIds) {
        iEptPriceTagService.permissions(tokenService.getLoginUser(ServletUtils.getRequest()), tagIds);
        if (!iEptPriceTagService.removeByIds(Arrays.asList(tagIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 检测价签code是否重复
     *
     * @param tag 价签数据
     */
    @PostMapping("/exist")
    public Object exist(@RequestBody EptPriceTag tag) {
        return iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tag.getTagCode()).ne(tag.getTagId() != null, EptPriceTag::getTagId, tag.getTagId()).count() > 0;
    }

    /**
     * 根据价签编码获取价签管理详细信息
     *
     * @param tagCode 价签编码
     */
    @SuccessHandle
    @ApiOperation("获取价签管理详细信息（根据价签编码）")
    @PreAuthorize("hasAuthority('priceTag:priceTag:query')")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(@NotNull(message = "tag.code.empty") String tagCode) {
        EptPriceTag tag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();
        if (tag == null) {
            throw new CustomI18nException("data.queue.empty", tagCode);
        }
        EptPriceTagVo vo = CglibBeanCopierUtils.copyProperties(tag, EptPriceTagVo.class);

        if (vo.getGoodsId() != null) {
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptGoods::getGoodsName).eq(EptGoods::getGoodsId, vo.getGoodsId());
            EptGoods goods = iEptGoodsService.getOne(wrapper);
            if (goods != null) {
                vo.setGoodsName(goods.getGoodsName());
            }
        }

        LambdaQueryWrapper<EptGoodsRef> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EptGoodsRef::getTagId, tag.getTagId());
        List<EptTagRefGoods> goodsList = tagGoodsRefMapper.selectList(queryWrapper).stream().map(t1 -> {
            EptTagRefGoods ref = new EptTagRefGoods();
            ref.setLabel(t1.getAlias());
            ref.setValue(t1.getGoodsRefId());
            return ref;
        }).collect(Collectors.toList());

        if (goodsList.isEmpty() && tag.getGoodsId() != null) {
            EptTagRefGoods ref = new EptTagRefGoods();
            ref.setLabel("a");
            ref.setValue(tag.getGoodsId());
            goodsList.add(ref);
        }

        if (tag.getTemplateId() != null) {
            LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptTemplate::getAlias).eq(EptTemplate::getTemplateId, tag.getTemplateId());
            EptTemplate template = iEptTemplateService.getOne(wrapper);
            if (template != null && template.getAlias() != null) {
                Set<String> strings = Arrays.stream(template.getAlias().split(",")).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
                Set<String> collected = goodsList.stream().map(EptTagRefGoods::getLabel).collect(Collectors.toSet());
                for (String string : strings) {
                    if (!collected.contains(string)) {
                        EptTagRefGoods ref = new EptTagRefGoods();
                        ref.setLabel(string);
                        goodsList.add(ref);
                    }
                }
            }
        }

        vo.setRefGoods(goodsList);

        return vo;
    }

    @ApiOperation("预览")
    @PreAuthorize("hasAuthority('priceTag:priceTag:bind')")
    @SuccessHandle
    @PostMapping("preview")
    public Object preview(@RequestBody JSONObject jo) {
        Long id = jo.getLong("templateId");
        if (id == null) {
            throw new CustomI18nException("form.input.key.empty");
        }

        EptTemplateSubs subs = iModuleService.readCacheTemplate(id, t -> t.getObject("stage", EptTemplateSubs.class));
        if (subs == null) {
            throw new CustomI18nException("request.param.invalid");
        }

        Map<String, Long> map = iModuleService.refScreenGoods(jo, false);
        return iModuleService.multi(subs, map, t -> t == null ? "#" : ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG));
    }

    /**
     * 文件写入
     **/
    private void outWrite(HttpServletResponse resp, byte[] bytes, String filename) throws IOException {
        try (OutputStream out = resp.getOutputStream()) {
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        }
    }

    /**
     * 入库/转移(表格下载)
     */
    @GetMapping("{type}/xlsx")
    public void xlsx(HttpServletResponse resp, @PathVariable("type") String type) {
        try {
            Locale locale = tokenService.getBrowseLocale();
            String filename = String.format("%s.xlsx", RandomStringUtils.randomNumeric(5));
            String tagCode = MessageUtils.message(locale, "poi.head.tag.code");
            List<List<String>> headers = new ArrayList<>(List.of(List.of(tagCode)));
            if ("shift".equals(type)) {
                String storeNo = MessageUtils.message(locale, "poi.head.store.no");
                headers.add(List.of(storeNo));
            }
            byte[] bytes = EasyExcelUtils.exportExcel(RandomStringUtils.randomNumeric(5), headers, null);
            outWrite(resp, bytes, filename);
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e);
        }
    }

    /**
     * 价签转移
     */
    @SuccessHandle
    @PostMapping("{type}/xlsx")
    public Object xlsx(HttpServletRequest request, @NotNull MultipartFile file, @PathVariable("type") String type) throws IOException {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if ("shift".equals(type)) {
            return iEptPriceTagService.shift(file.getBytes(), loginUser);
        } else if ("warehouse".equals(type)) {
            return iEptPriceTagService.warehouse(file.getBytes(), loginUser);
        }
        return new CustomI18nException();
    }

    /**
     * 批量绑定模版
     */
    @ApiOperation("价签批量绑定模板下载")
    @GetMapping("xlsx")
    public void downloadTemplate(HttpServletRequest request, HttpServletResponse resp) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        try (OutputStream out = resp.getOutputStream()) {
            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("tag.batch.bind.file", locale);
            String[] templates = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().eq(EptTemplate::getMajor, "0").eq(EptTemplate::getDeptId, sysUser.getDeptId())).stream().map(EptTemplate::getTemplateName).toArray(String[]::new);
            String[] stations = iEptStationService.list(new LambdaQueryWrapper<EptStation>().eq(EptStation::getDeptId, sysUser.getDeptId())).stream().map(EptStation::getStationNum).toArray(String[]::new);
            // 表头
            List<List<String>> strings = RefUtils.refColumnsList(EptPriceTagVo.class, Relations.class, locale);
            Map<Integer, String[]> map = new HashMap<>();
            map.put(1, templates);
            map.put(3, stations);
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
     * @param file 批量绑定文件
     */
    @SuccessHandle(false)
    @PostMapping("xlsx")
    public Object parseTemplate(@NotNull MultipartFile file) throws Exception {
        int i = iEptPriceTagService.bachBind(file.getBytes(), file.getOriginalFilename());
        return MessageUtils.message("tag.batch.bind.success", i);
    }


    @SuccessHandle(false)
    @ApiOperation("价签保存与下发")
    @PreAuthorize("hasAuthority('priceTag:priceTag:bind')")
    @PutMapping("/saveAndSend")
    public Object bind(@RequestBody EptPriceTagVo vo) {
        iEptPriceTagService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), vo.getTagId());
        iEptPriceTagService.bind(vo);
        return "SUCCESS";
    }

    @ApiOperation("价签电量提醒")
    @SuccessHandle
    @PreAuthorize("hasAuthority('priceTag:priceTag:query')")
    @GetMapping("/powerState")
    public Object powerState() {
        return iEptPriceTagService.powerState(new EptPriceTag());
    }

    @Deprecated
    @SuccessHandle
    @ApiOperation("价签闪灯")
    @PreAuthorize("hasAuthority('priceTag:priceTag:query')")
    @GetMapping("/light")
    public Object tagLight(int color, int times, String tagCode) {
        if (tagCode == null || tagCode.isEmpty()) {
            throw new CustomI18nException("tag.code.empty");
        }
        EptPriceTag[] tags = iEptPriceTagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStationId).eq(EptPriceTag::getTagCode, tagCode).oneOpt().map(t -> new EptPriceTag[]{t}).orElse(new EptPriceTag[0]);
        if (tags.length == 0) {
            throw new CustomI18nException("data.queue.empty", tagCode);
        }
        return iEptPriceTagService.light(color, times, tags);
    }

    @SuccessHandle
    @ApiOperation("价签闪灯")
    @PreAuthorize("hasAuthority('priceTag:priceTag:query')")
    @PostMapping("/light")
    public Object light(@RequestBody EptTagLight light) {
        String[] ids = light.getTags();
        if (ids == null || ids.length == 0) {
            throw new CustomI18nException("tag.code.empty");
        }
        List<EptPriceTag> tags = iEptPriceTagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStationId).eq(ids.length == 1, EptPriceTag::getTagId, ids[0]).in(ids.length > 1, EptPriceTag::getTagId, Arrays.asList(ids)).list();
        if (tags.isEmpty()) {
            throw new CustomI18nException("data.queue.empty", Arrays.asList(ids));
        }
        return iEptPriceTagService.light(light.getColor(), light.getTimes(), tags.toArray(EptPriceTag[]::new));
    }

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    @GetMapping("shift")
    public Object shift(@NotNull(message = "sunlux.dept.from.empty") Long from, @NotNull(message = "sunlux.dept.to.empty") Long to) {
        return iEptPriceTagService.refModify(from, to);
    }

    /**
     * 价签转移
     */
    @PostMapping("shift")
    public Object shift(@RequestBody @Valid ShiftModel momo) {
        Long[] forms = momo.getList();
        if (forms == null || forms.length == 0) return 0;
        return iEptPriceTagService.refModify(momo.getTo(), forms);
    }


    /**
     * @param from 转出门店
     */
    @GetMapping("recover")
    public Object recover(@NotNull(message = "sunlux.dept.from.empty") Long from) {
        return iEptPriceTagService.recover(from);
    }

    /**
     * @param list 转出门店
     */
    @PostMapping("recover")
    public Object recover(@RequestBody Long[] list) {
        return iEptPriceTagService.recover(list);
    }

}