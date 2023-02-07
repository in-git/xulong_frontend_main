package com.vanvov.modules.firmware.controller;

import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.firmware.domain.EptFirmware;
import com.vanvov.modules.firmware.service.IEptFirmwareService;
import com.vanvov.modules.firmware.vo.EptFirmwareVo;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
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
 * @description 固件版本控制器
 * @date 2023-02-06
 */

@Api(value = "固件版本控制器", tags = {"固件版本管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/firmware/firmware")
public class EptFirmwareController {
    private final IEptFirmwareService iEptFirmwareService;

    /**
     * 查询固件版本
     */
    @ApiOperation("查询固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:list')")
    @GetMapping("/list")
    public Object list(EptFirmwareVo param) {
        return iEptFirmwareService.mListPage(param);
    }

    /**
     * 导出固件版本
     */
    @ApiOperation("导出固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:export')")
    @GetMapping("/export")
    public Object export(EptFirmwareVo param) {
        List<EptFirmwareVo> list = iEptFirmwareService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptFirmwareVo.class, "固件版本", null);
            String name = "/" + UUID.randomUUID() + "_固件版本.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("固件版本数据导出失败");
        }
    }

    /**
     * 获取固件版本详细信息
     */
    @ApiOperation("获取固件版本详细信息")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:query')")
    @GetMapping("/{firmwareId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("firmwareId") Long firmwareId) {
        EptFirmware obj = iEptFirmwareService.getById(firmwareId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + firmwareId + "]相关的固件版本");
        }
        return obj;
    }

    /**
     * 新增固件版本
     */
    @ApiOperation("新增固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:add')")
    @Log(title = "固件版本", businessType = BusinessType.INSERT)
    @PostMapping
    public Object add(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.addVo(vo, EptFirmware.class)) {
            throw new CustomException("固件版本添加失败");
        }
        return vo;
    }

    /**
     * 修改固件版本
     */
    @ApiOperation("修改固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:edit')")
    @Log(title = "固件版本", businessType = BusinessType.UPDATE)
    @PutMapping
    public Object edit(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.editVo(vo, EptFirmware.class)) {
            throw new CustomException("固件版本修改失败");
        }
        return vo;
    }

    /**
     * 删除固件版本
     */
    @ApiOperation("删除固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:remove')")
    @Log(title = "固件版本", businessType = BusinessType.DELETE)
    @DeleteMapping("/{firmwareIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] firmwareIds) {
        if (!iEptFirmwareService.removeByIds(Arrays.asList(firmwareIds))) {
            throw new CustomException("固件版本删除失败");
        }
        return "固件版本删除成功";
    }
}
