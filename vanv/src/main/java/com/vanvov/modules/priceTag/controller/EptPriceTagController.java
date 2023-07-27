package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.img.ImgUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.domain.EptTemplateJson;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.priceTag.vo.EptTagLight;
import com.vanvov.modules.priceTag.vo.TagBatchBindVo;
import com.vanvov.modules.priceTag.vo.TagBatchVo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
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
import java.io.FileOutputStream;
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

    private final IModuleService iModuleService;

    private final TokenService tokenService;

    /**
     * 查询价签
     */
    @ApiOperation("查询价签")
    @ResourceURL
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:list')")
    @GetMapping("/list")
    public Object list(EptPriceTagVo param) {
        IPage<EptPriceTagVo> iPage = iEptPriceTagService.mListPage(param);
        iPage.setRecords(iPage.getRecords().stream().peek(t -> {
            if (t.getSoc() != null) {
                int soc = t.getSoc() > 2500 ? (int) ((t.getSoc() - 2500) / (float) (3200 - 2500) * 100) : (t.getSoc() > 100 ? 100 : t.getSoc());
                t.setSoc(Math.min(soc, 100));
            }
            boolean isUpgraded = StringUtils.isBlank(t.getFwTarget()) || (t.getFwTarget().equals(t.getFwVersion()));
            t.setUpgraded(isUpgraded ? "UPGRADED" : "UPGRADING");

        }).collect(Collectors.toList()));
        return iPage;
    }

    /**
     * 导出价签
     */
    @ApiOperation("导出价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:export')")
    @GetMapping("/export")
    public Object export(EptPriceTagVo param) {
        List<EptPriceTagVo> list = iEptPriceTagService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptPriceTagVo.class, "价签", null);
            String name = UUID.randomUUID() + "_价签.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取价签详细信息
     */
    @ResourceURL
    @ApiOperation("获取价签详细信息")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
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
    @GenParamValue(scope = true)
    @ApiOperation("新增价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:add')")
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
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptPriceTagVo vo) {
        if (!iEptPriceTagService.editVo(vo, EptPriceTag.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除价签
     */
    @ApiOperation("删除价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:remove')")
    @DeleteMapping("/{tagIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] tagIds) {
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
     * 统计模板下绑定价签个数
     *
     * @param id 模板ID
     */
    @SuccessHandle
    @ApiOperation("价签-统计已绑定价签数量")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @GetMapping("/countEPTsUnderTpl")
    public Object countTemplateBind(@NotNull(message = "form.input.key.empty") @RequestParam("templateId") Long id) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, id);
        return iEptPriceTagService.count(wrapper);
    }

    /**
     * 根据价签编码获取价签管理详细信息
     *
     * @param tagCode 价签编码
     */
    @SuccessHandle
    @ApiOperation("获取价签管理详细信息（根据价签编码）")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(@NotNull(message = "tag.code.empty") String tagCode) {

        EptPriceTag tag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();
        if (tag == null) {
            throw new CustomI18nException("data.queue.empty", tagCode);
        }
        EptPriceTagVo vo = CglibBeanCopierUtils.copyProperties(tag, EptPriceTagVo.class);

        if (vo.getGoodsId() != null) {
            iEptGoodsService.lambdaQuery().select(EptGoods::getGoodsName).eq(EptGoods::getGoodsId, vo.getGoodsId()).oneOpt().ifPresent(t -> vo.setGoodsName(t.getGoodsName()));
        }
        return vo;
    }

    /**
     * 价签绑定效果预览
     *
     * @return 预览URL
     */
    @ApiOperation("绑定预览")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @SuccessHandle
    @GetMapping("/clickTplPreviewWithGoods")
    public Object tplGoodsEPTTie(@NotNull(message = "form.input.key.empty") @RequestParam("templateId") Long tplId, @NotNull(message = "form.input.key.empty") @RequestParam("goodsId") Long goodsId) {
        EptTemplateJson json = iModuleService.readCacheTemplate(tplId);
        if (json == null) {
            throw new CustomI18nException("request.param.invalid");
        }
        json.getStage().setGoodsId(goodsId);
        return iModuleService.render(json, t -> t == null ? "#" : ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG));
    }

    /**
     * @param type 0批量商品 1批量改价
     */
    @ApiOperation("价签模板下载")
    @GetMapping("xlsx")
    public void downloadTemplate(HttpServletRequest request, HttpServletResponse resp, String type) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        try (OutputStream out = resp.getOutputStream()) {
            byte[] bytes;
            String name = MessageUtils.message("tag.batch.file");
            // 价签模版
            if ("0".equals(type)) {
                String[] station = iEptStationService.list(new LambdaQueryWrapper<EptStation>().eq(EptStation::getDeptId, sysUser.getDeptId())).stream().map(EptStation::getStationNum).toArray(String[]::new);
                String[] size = iEptPriceTagService.mSizeList().keySet().stream().map(String::valueOf).toArray(String[]::new);
                String[] color = new String[]{"黑白红", "黑白黄", "黑白"};
                // 表头
                List<List<String>> header = iEptPriceTagService.excelTitle(TagBatchVo.class, Map::values).stream().map(MessageUtils::message).map(Arrays::asList).collect(Collectors.toList());

                Map<Integer, String[]> map = new HashMap<>();
                map.put(0, station);
                map.put(2, size);
                map.put(3, color);
                bytes = EasyExcelUtils.exportExcel(name, header, map);
            } else {
                name = MessageUtils.message("tag.batch.bind.file");
                String[] objects = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().eq(EptTemplate::getDeptId, sysUser.getDeptId())).stream().map(EptTemplate::getTemplateName).toArray(String[]::new);
                // 表头
                List<List<String>> header = iEptPriceTagService.excelTitle(TagBatchBindVo.class, Map::values).stream().map(MessageUtils::message).map(Arrays::asList).collect(Collectors.toList());
                Map<Integer, String[]> map = new HashMap<>();
                map.put(0, objects);
                bytes = EasyExcelUtils.exportExcel(name, header, map);
            }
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
     * @param file 文件
     * @param type 0批量商品 1批量改价
     */
    @SuccessHandle(1)
    @PostMapping("xlsx")
    public Object parseTemplate(HttpServletRequest request, @NotNull MultipartFile file, String type) throws Exception {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        if ("0".equals(type)) {
            int i = iEptPriceTagService.bachWrite(file.getBytes(), sysUser.getDeptId());
            return MessageUtils.message("tag.batch.success", i);
        } else {
            int i = iEptPriceTagService.bachBind(file.getBytes(), sysUser.getDeptId(), file.getOriginalFilename());
            return MessageUtils.message("tag.batch.bind.success", i);
        }
    }


    @SuccessHandle(1)
    @ApiOperation("价签保存与下发")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @PutMapping("/saveAndSend")
    public Object bind(@RequestBody EptPriceTagVo vo) {
        iEptPriceTagService.bind(vo);
        return "SUCCESS";
    }

    @ApiOperation("价签电量提醒")
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/powerState")
    public Object powerState() {
        return iEptPriceTagService.powerState(new EptPriceTag());
    }

    @Deprecated
    @SuccessHandle
    @ApiOperation("价签闪灯")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/light")
    public Object tagLight(int color, int times, String tagCode) {
        if (tagCode == null || tagCode.length() == 0) {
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
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @PostMapping("/light")
    public Object light(@RequestBody EptTagLight light) {
        String[] ids = light.getTags();
        if (ids == null || ids.length == 0) {
            throw new CustomI18nException("tag.code.empty");
        }
        List<EptPriceTag> tags = iEptPriceTagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStationId).eq(ids.length == 1, EptPriceTag::getTagId, ids[0]).in(ids.length > 1, EptPriceTag::getTagId, Arrays.asList(ids)).list();
        if (tags.size() == 0) {
            throw new CustomI18nException("data.queue.empty", Arrays.asList(ids));
        }
        return iEptPriceTagService.light(light.getColor(), light.getTimes(), tags.toArray(EptPriceTag[]::new));
    }
}