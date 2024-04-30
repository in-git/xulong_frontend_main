package com.vanvov.modules.queue.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
import com.vanvov.modules.queue.vo.EptMediaQueueVo;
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
 * @description LCD下发记录控制器
 * @date 2024-03-01
 */

@Api(value = "LCD下发记录控制器", tags = {"LCD下发记录管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/media/queue")
public class EptMediaQueueController {
    private final IEptMediaQueueService iEptMediaQueueService;

    /**
     * 查询LCD下发记录
     */
    @GenParamValue
    @ApiOperation("查询LCD下发记录")
    @PreAuthorize("hasPermission(#baseReq,'media:queue:list,media:queue:query')")
    @GetMapping("/list")
    public Object list(EptMediaQueueVo param) {
        return iEptMediaQueueService.mListPage(param);
    }

    /**
     * 获取LCD下发记录详细信息
     */
    @ApiOperation("获取LCD下发记录详细信息")
    @PreAuthorize("hasAuthority('media:queue:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("queueId") Long queueId) {
        EptMediaQueue obj = iEptMediaQueueService.getById(queueId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", queueId);
        }
        return obj;
    }

    /**
     * 新增LCD下发记录
     */
    @ApiOperation("新增LCD下发记录")
    @PreAuthorize("hasAuthority('media:queue:add')")
    @PostMapping
    public Object add(@RequestBody EptMediaQueueVo vo) {
        if (!iEptMediaQueueService.addVo(vo, EptMediaQueue.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改LCD下发记录
     */
    @ApiOperation("修改LCD下发记录")
    @PreAuthorize("hasAuthority('media:queue:edit')")
    @PutMapping
    public Object edit(@RequestBody EptMediaQueueVo vo) {
        if (!iEptMediaQueueService.editVo(vo, EptMediaQueue.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除LCD下发记录
     */
    @ApiOperation("删除LCD下发记录")
    @PreAuthorize("hasAuthority('media:queue:remove')")
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] queueIds) {
        if (!iEptMediaQueueService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
