package com.vanvov.modules.goods.record.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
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
import java.util.Arrays;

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
    @GenParamValue
    @ApiOperation("查询变价记录")
    @PreAuthorize("hasPermission(#baseReq,'goods:record:list,goods:record:query')")
    @GetMapping("/list")
    public Object list(EptGoodsRecordVo param) {
        return iEptGoodsRecordService.mListPage(param);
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
