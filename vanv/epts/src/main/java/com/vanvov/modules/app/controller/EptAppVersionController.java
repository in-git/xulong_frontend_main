package com.vanvov.modules.app.controller;

import com.vanvov.common.annotation.AuthIgnore;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.app.domain.EptAppVersion;
import com.vanvov.modules.app.service.IEptAppVersionService;
import com.vanvov.modules.app.vo.EptAppVersionVo;
import com.vanvov.modules.common.annotation.SuccessHandle;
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
 * @description APP版本信息控制器
 * @date 2024-03-25
 */

@Api(value = "APP版本信息控制器", tags = {"APP版本信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/app/version")
public class EptAppVersionController {
    private final IEptAppVersionService iEptAppVersionService;

    /**
     * 查询APP版本信息
     */
    @ApiOperation("查询APP版本信息")
    @PreAuthorize("hasPermission(#baseReq,'app:version:list,app:version:query')")
    @GetMapping("/list")
    public Object list(EptAppVersionVo param) {
        return iEptAppVersionService.mListPage(param);
    }

    /**
     * 获取APP版本信息详细信息
     */
    @ApiOperation("获取APP版本信息详细信息")
    @PreAuthorize("hasAuthority('app:version:query')")
    @GetMapping("/{versionName}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("versionName") String versionName) {
        EptAppVersion obj = iEptAppVersionService.getById(versionName);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", versionName);
        }
        return obj;
    }

    /**
     * 新增APP版本信息
     */
    @ApiOperation("新增APP版本信息")
    @PreAuthorize("hasAuthority('app:version:add')")
    @PostMapping
    public Object add(@RequestBody EptAppVersionVo vo) {
        if (!iEptAppVersionService.addVo(vo, EptAppVersion.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改APP版本信息
     */
    @ApiOperation("修改APP版本信息")
    @PreAuthorize("hasAuthority('app:version:edit')")
    @PutMapping
    public Object edit(@RequestBody EptAppVersionVo vo) {
        if (!iEptAppVersionService.editVo(vo, EptAppVersion.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除APP版本信息
     */
    @ApiOperation("删除APP版本信息")
    @PreAuthorize("hasAuthority('app:version:remove')")
    @DeleteMapping("/{versionNames}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable String[] versionNames) {
        if (!iEptAppVersionService.removeByIds(Arrays.asList(versionNames))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * @param platform 平台类型
     * @param integer  版号
     */
    @AuthIgnore
    @GetMapping("latest")
    @SuccessHandle
    public Object latest(@RequestParam("platform") String platform, @RequestParam("code") Integer integer) {
        return iEptAppVersionService.latest(platform, integer);
    }
}