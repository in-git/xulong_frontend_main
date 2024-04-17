package com.vanvov.modules.goods.record.controller;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.goods.record.domain.EptGoodsRecord;
import com.vanvov.modules.goods.record.service.IEptGoodsRecordService;
import com.vanvov.modules.goods.record.vo.EptGoodsRecordVo;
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
 * @description 变价记录控制器
 * @date 2024-04-16
 */

@Api(value = "变价记录控制器", tags = {"变价记录管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/record")
public class EptGoodsRecordController {
    private final IEptGoodsRecordService iEptGoodsRecordService;

    /**
     * 查询变价记录
     */
    @ApiOperation("查询变价记录")
    @PreAuthorize("hasPermission(#baseReq,'goods:record:list,goods:record:query')")
    @GetMapping("/list")
    public Object list(EptGoodsRecordVo param) {
        return iEptGoodsRecordService.mListPage(param);
    }

    /**
     * 导出变价记录
     */
    @ApiOperation("导出变价记录")
    @PreAuthorize("hasAuthority('goods:record:export')")
    @GetMapping("/export")
    public Object export(EptGoodsRecordVo param) {
        List<EptGoodsRecordVo> list = iEptGoodsRecordService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptGoodsRecordVo.class, "变价记录", null);
            String name = "/" + UUID.randomUUID() + "_变价记录.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取变价记录详细信息
     */
    @ApiOperation("获取变价记录详细信息")
    @PreAuthorize("hasAuthority('goods:record:query')")
    @GetMapping("/{recordId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("recordId") Long recordId) {
        EptGoodsRecord obj = iEptGoodsRecordService.getById(recordId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", recordId);
        }
        return obj;
    }

    /**
     * 新增变价记录
     */
    @ApiOperation("新增变价记录")
    @PreAuthorize("hasAuthority('goods:record:add')")
    @PostMapping
    public Object add(@RequestBody EptGoodsRecordVo vo) {
        if (!iEptGoodsRecordService.addVo(vo, EptGoodsRecord.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改变价记录
     */
    @ApiOperation("修改变价记录")
    @PreAuthorize("hasAuthority('goods:record:edit')")
    @PutMapping
    public Object edit(@RequestBody EptGoodsRecordVo vo) {
        if (!iEptGoodsRecordService.editVo(vo, EptGoodsRecord.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除变价记录
     */
    @ApiOperation("删除变价记录")
    @PreAuthorize("hasAuthority('goods:record:remove')")
    @DeleteMapping("/{recordIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] recordIds) {
        if (!iEptGoodsRecordService.removeByIds(Arrays.asList(recordIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
