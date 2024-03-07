package com.vanvov.modules.device.controller;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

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
    private final IEptMediaDeviceService iEptMediaDeviceService;

    /**
     * 查询LCD设备
     */
    @ApiOperation("查询LCD设备")
    @PreAuthorize("hasPermission(#baseReq,'media:device:list,media:device:query')")
    @GetMapping("/list")
    public Object list(EptMediaDeviceVo param) {
        return iEptMediaDeviceService.mListPage(param);
    }

    /**
     * 导出LCD设备
     */
    @ApiOperation("导出LCD设备")
    @PreAuthorize("hasAuthority('media:device:export')")
    @GetMapping("/export")
    public Object export(EptMediaDeviceVo param) {
        List<EptMediaDeviceVo> list = iEptMediaDeviceService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptMediaDeviceVo.class, "LCD设备", null);
            String name = "/" + UUID.randomUUID() + "_LCD设备.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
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
        vo.setStatus("0");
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
}
