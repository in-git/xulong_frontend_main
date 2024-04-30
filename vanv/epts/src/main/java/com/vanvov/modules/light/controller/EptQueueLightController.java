package com.vanvov.modules.light.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.light.domain.EptQueueLight;
import com.vanvov.modules.light.service.IEptQueueLightService;
import com.vanvov.modules.light.vo.EptQueueLightVo;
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
 * @description 闪灯记录控制器
 * @date 2024-03-01
 */

@Api(value = "闪灯记录控制器", tags = {"闪灯记录管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/queue/light")
public class EptQueueLightController {
    private final IEptQueueLightService iEptQueueLightService;

    /**
     * 查询闪灯记录
     */
    @GenParamValue
    @ApiOperation("查询闪灯记录")
    @PreAuthorize("hasPermission(#baseReq,'queue:light:list,queue:light:query')")
    @GetMapping("/list")
    public Object list(EptQueueLightVo param) {
        return iEptQueueLightService.mListPage(param);
    }

    /**
     * 获取闪灯记录详细信息
     */
    @ApiOperation("获取闪灯记录详细信息")
    @PreAuthorize("hasAuthority('queue:light:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("queueId") Long queueId) {
        EptQueueLight obj = iEptQueueLightService.getById(queueId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", queueId);
        }
        return obj;
    }

    /**
     * 新增闪灯记录
     */
    @ApiOperation("新增闪灯记录")
    @PreAuthorize("hasAuthority('queue:light:add')")
    @PostMapping
    public Object add(@RequestBody EptQueueLightVo vo) {
        if (!iEptQueueLightService.addVo(vo, EptQueueLight.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改闪灯记录
     */
    @ApiOperation("修改闪灯记录")
    @PreAuthorize("hasAuthority('queue:light:edit')")
    @PutMapping
    public Object edit(@RequestBody EptQueueLightVo vo) {
        if (!iEptQueueLightService.editVo(vo, EptQueueLight.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除闪灯记录
     */
    @ApiOperation("删除闪灯记录")
    @PreAuthorize("hasAuthority('queue:light:remove')")
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] queueIds) {
        if (!iEptQueueLightService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
