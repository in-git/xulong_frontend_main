package com.vanvov.modules.publicize.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.modules.publicize.service.IEptPublicizeService;
import com.vanvov.modules.publicize.vo.EptPublicizeVo;
import com.vanvov.quartz.task.QuartzJobs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 广告投放控制器
 * @date 2024-05-17
 */

@Api(value = "广告投放控制器", tags = {"广告投放管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/publicize/publicize")
public class EptPublicizeController {
    private final QuartzJobs quartzJobs;
    private final IEptPublicizeService iEptPublicizeService;

    /**
     * 查询广告投放
     */
    @ApiOperation("查询广告投放")
    @PreAuthorize("hasPermission(#baseReq,'publicize:publicize:list,publicize:publicize:query')")
    @GetMapping("/list")
    public Object list(EptPublicizeVo param) {
        return iEptPublicizeService.mListPage(param);
    }

    /**
     * 获取广告投放详细信息
     */
    @ApiOperation("获取广告投放详细信息")
    @PreAuthorize("hasAuthority('publicize:publicize:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("id") Long id) {
        EptPublicize obj = iEptPublicizeService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        return obj;
    }

    /**
     * 新增广告投放
     */
    @SneakyThrows
    @GenParamValue
    @ApiOperation("新增广告投放")
    @PreAuthorize("hasAuthority('publicize:publicize:add')")
    @PostMapping
    public Object add(@RequestBody EptPublicizeVo vo) {
        if (!iEptPublicizeService.addVo(vo, EptPublicize.class)) {
            throw new CustomI18nException();
        }
        quartzJobs.join(vo);
        return vo;
    }

    /**
     * 修改广告投放
     */
    @SneakyThrows
    @ApiOperation("修改广告投放")
    @PreAuthorize("hasAuthority('publicize:publicize:edit')")
    @PutMapping
    public Object edit(@RequestBody EptPublicizeVo vo) {
        if (!iEptPublicizeService.editVo(vo, EptPublicize.class)) {
            throw new CustomI18nException();
        }
        quartzJobs.join(vo);
        return vo;
    }

    @SuccessHandle
    @PreAuthorize("hasAuthority('jobs:jobs:edit')")
    @PutMapping("enable")
    public Object enable(@RequestBody JSONObject object) throws SchedulerException {
        Long id = object.getLong("id");
        Long deptId = object.getLong("deptId");
        String value = "0".equals(object.getString("status")) ? "0" : "1";
        LambdaUpdateWrapper<EptPublicize> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptPublicize::getPublishStatus, value)
                .eq(EptPublicize::getId, id)
                .eq(EptPublicize::getDeptId, deptId);
        if (!iEptPublicizeService.update(wrapper)) {
            throw new CustomI18nException();
        }
        EptPublicize publicize = iEptPublicizeService.getById(id);
        quartzJobs.change(publicize);
        return publicize;
    }

    /**
     * 删除广告投放
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("删除广告投放")
    @PreAuthorize("hasAuthority('publicize:publicize:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) {
        List<Long> list = Arrays.asList(ids);

        if (!iEptPublicizeService.removeByIds(list)) {
            throw new CustomI18nException();
        }
        iEptPublicizeService.dropPublicize(list);
        return "SUCCESS";
    }
}
