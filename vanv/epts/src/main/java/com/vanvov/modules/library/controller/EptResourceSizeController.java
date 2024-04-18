package com.vanvov.modules.library.controller;

import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.library.domain.EptResourceSize;
import com.vanvov.modules.library.service.IEptResourceSizeService;
import com.vanvov.modules.library.vo.EptResourceSizeVo;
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
 * @description 素材尺寸控制器
 * @date 2024-03-01
 */

@Api(value = "素材尺寸控制器", tags = {"素材尺寸管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/library/size")
public class EptResourceSizeController {
    private final IEptResourceSizeService iEptResourceSizeService;


    /**
     * 查询所有素材尺寸
     */
    //@PreAuthorize("hasAuthority('library:size:query')")
    @GetMapping("/query")
    public Object query(EptResourceSizeVo param) {
        return iEptResourceSizeService.mList(param);
    }

    /**
     * 查询素材尺寸
     */
    //@PreAuthorize("hasPermission(#baseReq,'library:size:list,library:size:query')")
    @GetMapping("/list")
    public Object list(EptResourceSizeVo param) {
        return iEptResourceSizeService.mListPage(param);
    }


    /**
     * 获取素材尺寸详细信息
     */
    @ApiOperation("获取素材尺寸详细信息")
    @PreAuthorize("hasAuthority('library:size:query')")
    @GetMapping("/{sizeId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("sizeId") String sizeId) {
        EptResourceSize obj = iEptResourceSizeService.getById(sizeId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", sizeId);
        }
        return obj;
    }

    /**
     * 新增素材尺寸
     */
    @ApiOperation("新增素材尺寸")
    @PreAuthorize("hasAuthority('library:size:add')")
    @PostMapping
    public Object add(@RequestBody EptResourceSizeVo vo) {
        if (!iEptResourceSizeService.addVo(vo, EptResourceSize.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改素材尺寸
     */
    @ApiOperation("修改素材尺寸")
    @PreAuthorize("hasAuthority('library:size:edit')")
    @PutMapping
    public Object edit(@RequestBody EptResourceSizeVo vo) {
        if (!iEptResourceSizeService.editVo(vo, EptResourceSize.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除素材尺寸
     */
    @ApiOperation("删除素材尺寸")
    @PreAuthorize("hasAuthority('library:size:remove')")
    @DeleteMapping("/{sizeIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable String[] sizeIds) {
        if (!iEptResourceSizeService.removeByIds(Arrays.asList(sizeIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
