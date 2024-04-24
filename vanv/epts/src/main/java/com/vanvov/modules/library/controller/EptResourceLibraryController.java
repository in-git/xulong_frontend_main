package com.vanvov.modules.library.controller;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.library.vo.EptResourceLibraryVo;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.system.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;

/**
 * @author vanv
 * @version 1.0
 * @description 素材库控制器
 * @date 2024-03-01
 */

@Api(value = "素材库控制器", tags = {"素材库管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/library/library")
public class EptResourceLibraryController {
    private final TokenService tokenService;
    private final IEptStoreService iEptStoreService;
    private final IEptResourceLibraryService iEptResourceLibraryService;

    /**
     * 查询素材库
     */
    @ApiOperation("查询素材库")
    @PreAuthorize("hasPermission(#baseReq,'library:library:list,library:library:query')")
    @GetMapping("/list")
    public Object list(EptResourceLibraryVo param) {
        return iEptResourceLibraryService.mListPage(param);
    }

    /**
     * 获取素材库详细信息
     */
    @ApiOperation("获取素材库详细信息")
    @PreAuthorize("hasAuthority('library:library:query')")
    @GetMapping("/{resId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("resId") Long resId) {
        EptResourceLibrary obj = iEptResourceLibraryService.getById(resId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", resId);
        }
        return obj;
    }

    /**
     * 新增素材库
     */
    @GenParamValue
    @ResourceURL
    @ApiOperation("新增素材库")
    @PreAuthorize("hasAuthority('library:library:add')")
    @PostMapping
    public Object add(@RequestBody EptResourceLibraryVo vo) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 设置MD5
        vo.setMd5(StrUtils.md5());
        // 设置云存储
        vo.setOss(vo.getOss() == null ? "0" : vo.getOss());
        // 封面
        vo.setCover("1".equals(vo.getType()) ? vo.getCover() : "");
        // 设置审核状态
        vo.setStatus(loginUser.hasAnyRole("admin", "common", "manager") ? "0" : "1");
        if (!iEptResourceLibraryService.addVo(vo, EptResourceLibrary.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改素材库
     */
    @ApiOperation("修改素材库")
    @PreAuthorize("hasAuthority('library:library:edit')")
    @PutMapping
    public Object edit(@RequestBody EptResourceLibraryVo vo) {
        // 设置MD5
        vo.setMd5(StrUtils.md5());
        // 设置云存储
        vo.setOss(vo.getOss() == null ? "0" : vo.getOss());
        // 封面
        vo.setCover("1".equals(vo.getType()) ? vo.getCover() : "");
        // 打回状态设置为审核中
        vo.setStatus("2".equals(vo.getStatus()) ? "1" : vo.getStatus());
        if (!iEptResourceLibraryService.editVo(vo, EptResourceLibrary.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除素材库
     */
    @ApiOperation("删除素材库")
    @PreAuthorize("hasAuthority('library:library:remove')")
    @DeleteMapping("/{resIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] resIds) {
        if (!iEptResourceLibraryService.removeByIds(Arrays.asList(resIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 素材驳回
     */
    @PreAuthorize("hasRole('admin')")
    @PostMapping("reject")
    public Object reject(@RequestBody EptResourceLibraryVo library) {
        if (!iEptResourceLibraryService.reject(library)) {
            throw new CustomI18nException();
        }
        return library;
    }

    /**
     * 素材审核通过
     */
    @PreAuthorize("hasRole('admin')")
    @GetMapping("through/{resIds}")
    public Object through(@NotEmpty(message = "主键不能为空") @PathVariable Long[] resIds) {
        if (!iEptResourceLibraryService.through(resIds)) {
            throw new CustomI18nException();
        }
        return resIds;
    }


    @SuccessHandle
    @PreAuthorize("hasAuthority('library:library:edit')")
    @GetMapping("sync")
    public Object sync(HttpServletRequest request) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();

        Long deptId = sysUser.getDeptId();
        Long parentId = iEptStoreService.parent(deptId);

        return iEptResourceLibraryService.sync(deptId, parentId);
    }
}
