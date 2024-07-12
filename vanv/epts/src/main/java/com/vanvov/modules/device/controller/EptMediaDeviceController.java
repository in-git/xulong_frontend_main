package com.vanvov.modules.device.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.*;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.ReflectExcelUtils;
import com.vanvov.modules.common.vo.ShiftModel;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.device.vo.EptBoundThemeVo;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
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
 * @description LCD设备控制器
 * @date 2024-03-01
 */

@Api(value = "LCD设备控制器", tags = {"LCD设备管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/media/device")
public class EptMediaDeviceController {
    private final TokenService tokenService;
    private final IEptMediaDeviceService iEptMediaDeviceService;

    /**
     * 查询LCD设备
     */
    @ApiOperation("查询LCD设备")
    @PreAuthorize("hasPermission(#baseReq,'media:device:list,media:device:query')")
    @GetMapping("/list")
    public Object list(EptMediaDeviceVo param) {
        IPage<EptMediaDeviceVo> iPage = iEptMediaDeviceService.mListPage(param);
        List<EptMediaDeviceVo> mediaDeviceVos = iEptMediaDeviceService.refResultMap(param.getDeptId(), iPage.getRecords());
        iPage.setRecords(mediaDeviceVos);
        return iPage;
    }


    /**
     * 导出LCD设备清单
     */
    @ApiOperation("LCD清单导出")
    @PreAuthorize("hasAuthority('media:device:export')")
    @GetMapping("/manifest")
    public void manifest(HttpServletResponse resp, EptMediaDeviceVo param) {
        Locale locale = tokenService.getBrowseLocale();
        // 表头
        List<List<String>> heads = RefUtils.refColumnsList(EptMediaDeviceVo.class, Manifest.class, locale);
        // 数据项
        List<EptMediaDeviceVo> list = iEptMediaDeviceService.mList(param);
        list = iEptMediaDeviceService.refResultMap(param.getDeptId(), list);

        Class<EptMediaDeviceVo> tClass = ReflectExcelUtils.reflectField(EptMediaDeviceVo.class);
        ReflectExcelUtils.makeFieldValue(tClass, list);

        List<List<String>> values = RefUtils.refAnnotData(EptMediaDeviceVo.class, Manifest.class, field -> field.getAnnotation(Manifest.class).value(), list);
        try (OutputStream out = resp.getOutputStream()) {
            byte[] bytes = EasyExcelUtils.exportExcel(heads, values);

            String name = MessageUtils.message("filename.lcd.manifest", locale);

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
    @PreAuthorize("hasAuthority('media:device:export')")
    @GetMapping("/relations")
    public void relations(HttpServletResponse resp, EptMediaDeviceVo param) {
        Locale locale = tokenService.getBrowseLocale();
        // 表头
        List<List<String>> heads = RefUtils.refColumnsList(EptMediaDeviceVo.class, Relations.class, locale);

        // 数据项
        List<EptMediaDeviceVo> list = iEptMediaDeviceService.mList(param);
        list = iEptMediaDeviceService.refResultMap(param.getDeptId(), list);

        Class<EptMediaDeviceVo> tClass = ReflectExcelUtils.reflectField(EptMediaDeviceVo.class);
        ReflectExcelUtils.makeFieldValue(tClass, list);

        List<List<String>> values = RefUtils.refAnnotData(EptMediaDeviceVo.class, Relations.class, field -> field.getAnnotation(Relations.class).value(), list);
        try (OutputStream out = resp.getOutputStream()) {
            byte[] bytes = EasyExcelUtils.exportExcel(heads, values);

            String name = MessageUtils.message("filename.lcd.relations", locale);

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
     * 获取LCD设备详细信息
     */
    @ApiOperation("获取LCD设备详细信息")
    @PreAuthorize("hasAuthority('media:device:query')")
    @GetMapping("/{mediaId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("mediaId") String mediaId) {
        EptMediaDevice obj = iEptMediaDeviceService.getById(mediaId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", mediaId);
        }
        return obj;
    }

    /**
     * 新增LCD设备
     */
    @ResourceURL
    @GenParamValue
    @ApiOperation("新增LCD设备")
    @PreAuthorize("hasAuthority('media:device:add')")
    @PostMapping
    public Object add(@RequestBody EptMediaDeviceVo vo) {
        if (!iEptMediaDeviceService.addVo(vo, EptMediaDevice.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改LCD设备
     */
    @ApiOperation("修改LCD设备")
    @PreAuthorize("hasAuthority('media:device:edit')")
    @PutMapping
    public Object edit(@RequestBody EptMediaDeviceVo vo) {
        if (!iEptMediaDeviceService.editVo(vo, EptMediaDevice.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除LCD设备
     */
    @ApiOperation("删除LCD设备")
    @PreAuthorize("hasAuthority('media:device:remove')")
    @DeleteMapping("/{mediaIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable String[] mediaIds) {
        if (!iEptMediaDeviceService.removeByIds(Arrays.asList(mediaIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 检测LCD编码是否重复
     *
     * @param vo LCD数据
     */
    @PostMapping("/exist")
    public Object exist(@RequestBody EptMediaDeviceVo vo) {
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getMediaId).eq(EptMediaDevice::getMediaId, vo.getMediaId()).ne(vo.getMediaId() != null, EptMediaDevice::getMediaId, vo.getMediaId());
        return !iEptMediaDeviceService.list(wrapper).isEmpty();
    }

    /**
     * 根据价签编码获取价签管理详细信息
     *
     * @param tagCode 价签编码
     */
    @SuccessHandle
    @ApiOperation("LCD详细")
    @PreAuthorize("hasAuthority('media:device:query')")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(HttpServletRequest request, @NotNull(message = "lcd.code.empty") String tagCode) {
        return iEptMediaDeviceService.getInfoByCode(request, tagCode);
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
     * 入库/转移/组名(表格下载)
     */
    @GetMapping("{type}/xlsx")
    public void xlsx(HttpServletResponse resp, @PathVariable("type") String type) {
        try {
            Locale locale = tokenService.getBrowseLocale();
            String filename = String.format("%s.xlsx", RandomStringUtils.randomNumeric(5));
            String tagCode = MessageUtils.message(locale, "poi.head.lcd.code");
            List<List<String>> headers = new ArrayList<>(List.of(List.of(tagCode)));
            if ("warehouse".equals(type) || "shift".equals(type)) {
                if ("shift".equals(type)) {
                    String storeNo = MessageUtils.message(locale, "poi.head.store.no");
                    headers.add(List.of(storeNo));
                }
            } else {
                String string = MessageUtils.message(locale, "poi.head.lcd.group");
                headers.add(List.of(string));
            }
            byte[] bytes = EasyExcelUtils.exportExcel(RandomStringUtils.randomNumeric(5), headers, null);
            outWrite(resp, bytes, filename);
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e);
        }
    }

    /**
     * 转移
     */
    @PostMapping("shift/xlsx")
    public Object shift(HttpServletRequest request, @NotNull MultipartFile file) throws IOException {
        return iEptMediaDeviceService.shift(file.getBytes(), tokenService.getLoginUser(request));
    }

    /**
     * 入库
     */
    @PreAuthorize("hasRole('admin')")
    @SuccessHandle
    @PostMapping("warehouse/xlsx")
    public Object warehouse(HttpServletRequest request, @NotNull MultipartFile file) throws IOException {
        return iEptMediaDeviceService.warehouse(file.getBytes(), tokenService.getLoginUser(request));
    }

    /**
     * 批量绑定模版
     */
    @ApiOperation("价签批量绑定模板下载")
    @GetMapping("xlsx")
    public void downloadTemplate(HttpServletRequest request, HttpServletResponse resp) {
        iEptMediaDeviceService.boundTemplate(request, resp);
    }

    /**
     * @param file 批量绑定文件
     */
    @SuccessHandle(false)
    @PostMapping("xlsx")
    public Object parseTemplate(@NotNull MultipartFile file) throws Exception {
        int i = iEptMediaDeviceService.refDevices(file.getBytes());
        return MessageUtils.message("lcd.batch.bind.success", i);
    }

    @SuccessHandle(false)
    @ApiOperation("保存与下发")
    @PutMapping(value = "bound")
    public Object bound(@RequestBody JSONObject jo) {
        if (!jo.containsKey("components")) {
            EptMediaDeviceVo vo = jo.toJavaObject(EptMediaDeviceVo.class);
            iEptMediaDeviceService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), vo.getMediaId());
            iEptMediaDeviceService.bound(vo);
        } else {
            EptBoundThemeVo vo = jo.toJavaObject(EptBoundThemeVo.class);
            iEptMediaDeviceService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), vo.getMediaId());
            iEptMediaDeviceService.bound(vo);
        }
        return "SUCCESS";
    }

    @SuccessHandle(false)
    @PostMapping("unbound")
    public Object unbound(@RequestBody EptMediaDeviceVo vo) {
        iEptMediaDeviceService.unbound(vo);
        return "SUCCESS";
    }

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    @GetMapping("shift")
    public Object shift(@NotNull(message = "sunlux.dept.from.empty") Long from, @NotNull(message = "sunlux.dept.to.empty") Long to) {
        return iEptMediaDeviceService.refModify(from, to);
    }

    /**
     * 价签转移
     */
    @PostMapping("shift")
    public Object shift(@RequestBody @Valid ShiftModel<String> momo) {
        String[] forms = momo.getList();
        if (forms == null || forms.length == 0) return 0;
        return iEptMediaDeviceService.refModify(momo.getTo(), forms);
    }


    /**
     * @param from 转出门店
     */
    @GetMapping("recover")
    public Object recover(@NotNull(message = "sunlux.dept.from.empty") Long from) {
        return iEptMediaDeviceService.recover(from);
    }

    /**
     * @param list 转出门店
     */
    @PostMapping("recover")
    public Object recover(@RequestBody String[] list) {
        return iEptMediaDeviceService.recover(list);
    }

    /**
     * 获取分组标签
     */
    @SuccessHandle
    @GetMapping("label/options")
    public Object options(HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        return iEptMediaDeviceService.options(loginUser.getUser().getDeptId());
    }

    /**
     * 设备分组
     */
    @SuccessHandle
    @PostMapping("label")
    public Object labels(HttpServletRequest request, @RequestBody JSONObject param) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        // 分组名
        String label = param.getString("label");
        // 分组设备
        List<String> mediaIds = param.getObject("mediaIds", new TypeReference<>() {
        });
        return iEptMediaDeviceService.labels(loginUser.getUser().getDeptId(), label, mediaIds);
    }

    @SuccessHandle
    @PostMapping("groups")
    public Object groups(HttpServletRequest request, @NotNull MultipartFile file) throws IOException {
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(file.getBytes());
        if (list.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }

        LoginUser loginUser = tokenService.getLoginUser(request);

        Locale locale = tokenService.getBrowseLocale(loginUser);

        final String code = MessageUtils.message(locale, "poi.head.lcd.code");
        final String group = MessageUtils.message(locale, "poi.head.lcd.group");

        Map<String, List<Map<String, String>>> tMap = list.stream().map(t -> {
            Map<String, String> map = new HashMap<>();
            map.put("id", t.get(code));
            map.put("group", t.get(group));
            return map;
        }).collect(Collectors.groupingBy(t -> t.get("group")));

        if (tMap.isEmpty()) return 0;

        Long deptId = loginUser.getUser().getDeptId();
        int sum = 0;
        for (Map.Entry<String, List<Map<String, String>>> entry : tMap.entrySet()) {
            sum += iEptMediaDeviceService.labels(deptId, entry.getKey(), entry.getValue().stream().map(t -> t.get("id")).collect(Collectors.toList()));
        }
        return sum;
    }

    /**
     * 迁移LCD
     */
    @Deprecated
    @SuccessHandle
    @PreAuthorize("hasRole('admin')")
    @GetMapping("move")
    public Object move() {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("where resolution_id in(select resolution_id from ept_resolution where code = '101')");
        IEptPriceTagService priceTagService = SpringUtils.getBean(IEptPriceTagService.class);
        List<EptPriceTag> priceTags = priceTagService.list(wrapper);
        if (priceTags == null || priceTags.isEmpty()) return 0;

        List<EptMediaDevice> devices = priceTags.stream().map(t -> {
            EptMediaDevice device = new EptMediaDevice();
            device.setMediaId(t.getTagCode());
            device.setMac(t.getMac());
            device.setStatus(t.getStatus());
            device.setLocation(t.getLocation());
            device.setUri(t.getImgSrc());
            device.setRef(t.getRef() == null ? new JSONArray() : t.getRef());
            device.setLastOnlineTime(t.getLastOnlineTime());
            device.setLastUpdateTime(t.getLastUpdateTime());
            device.setTemplateId(t.getTemplateId());
            device.setResolutionId(t.getResolutionId());
            device.setDeptId(t.getDeptId());
            device.setNLast(t.getNLast());
            device.setCreateBy(t.getCreateBy());
            device.setCreateTime(t.getCreateTime());
            return device;
        }).collect(Collectors.toList());

        if (iEptMediaDeviceService.saveOrUpdateBatch(devices)) {
            priceTagService.removeBatchByIds(priceTags);
            return devices.size();
        }
        return 0;
    }
}