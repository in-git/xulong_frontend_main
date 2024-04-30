package com.vanvov.modules.upgrade.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.upgrade.domain.EptQueueUpgrade;
import com.vanvov.modules.upgrade.service.IEptQueueUpgradeService;
import com.vanvov.modules.upgrade.vo.EptQueueUpgradeVo;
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
 * @description 升级记录控制器
 * @date 2024-03-01
 */

@Api(value = "升级记录控制器", tags = {"升级记录管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/queue/upgrade")
public class EptQueueUpgradeController {
    private final IEptQueueUpgradeService iEptQueueUpgradeService;

    /**
     * 查询升级记录
     */
    @GenParamValue
    @ApiOperation("查询升级记录")
    @PreAuthorize("hasPermission(#baseReq,'queue:upgrade:list,queue:upgrade:query')")
    @GetMapping("/list")
    public Object list(EptQueueUpgradeVo param) {
        return iEptQueueUpgradeService.mListPage(param);
    }

    /**
     * 获取升级记录详细信息
     */
    @ApiOperation("获取升级记录详细信息")
    @PreAuthorize("hasAuthority('queue:upgrade:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("queueId") Long queueId) {
        EptQueueUpgrade obj = iEptQueueUpgradeService.getById(queueId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", queueId);
        }
        return obj;
    }

    /**
     * 新增升级记录
     */
    @ApiOperation("新增升级记录")
    @PreAuthorize("hasAuthority('queue:upgrade:add')")
    @PostMapping
    public Object add(@RequestBody EptQueueUpgradeVo vo) {
        if (!iEptQueueUpgradeService.addVo(vo, EptQueueUpgrade.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改升级记录
     */
    @ApiOperation("修改升级记录")
    @PreAuthorize("hasAuthority('queue:upgrade:edit')")
    @PutMapping
    public Object edit(@RequestBody EptQueueUpgradeVo vo) {
        if (!iEptQueueUpgradeService.editVo(vo, EptQueueUpgrade.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除升级记录
     */
    @ApiOperation("删除升级记录")
    @PreAuthorize("hasAuthority('queue:upgrade:remove')")
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] queueIds) {
        if (!iEptQueueUpgradeService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
