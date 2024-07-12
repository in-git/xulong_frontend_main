package com.vanvov.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysDictData;
import com.vanvov.system.service.ISysDictDataService;
import com.vanvov.system.vo.SysDictDataVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 字典数据控制器
 * @date 2024-07-09
 */

@Api(value = "字典数据控制器", tags = {"字典数据管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController {
    private final ISysDictDataService iSysDictDataService;

    /**
     * 查询字典数据
     */
    @ApiOperation("查询字典数据")
    @PreAuthorize("hasPermission(#baseReq,'system:data:list,system:data:query')")
    @GetMapping("/list")
    public Object list(SysDictDataVo param) {
        IPage<SysDictDataVo> iPage = iSysDictDataService.mListPage(param);
        Map<String, Object> resp = new HashMap<>();
        resp.put("msg", "SUCCESS");
        resp.put("total", (int) iPage.getTotal());
        resp.put("rows", iPage.getRecords());
        resp.put("code", HttpStatus.OK.value());
        return resp;
    }

    /**
     * 获取字典数据详细信息
     */
    @SuccessHandle
    @ApiOperation("获取字典数据详细信息")
    @PreAuthorize("hasAuthority('system:data:query')")
    @GetMapping("/{dictId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("dictId") Long dictId) {
        SysDictData obj = iSysDictDataService.getById(dictId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", dictId);
        }
        return obj;
    }

    /**
     * 新增字典数据
     */
    @SuccessHandle
    @ApiOperation("新增字典数据")
    @PreAuthorize("hasAuthority('system:data:add')")
    @PostMapping
    public Object add(@RequestBody SysDictDataVo vo) {
        if (!iSysDictDataService.addVo(vo, SysDictData.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改字典数据
     */
    @SuccessHandle
    @ApiOperation("修改字典数据")
    @PreAuthorize("hasAuthority('system:data:edit')")
    @PutMapping
    public Object edit(@RequestBody SysDictDataVo vo) {
        if (!iSysDictDataService.editVo(vo, SysDictData.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除字典数据
     */
    @SuccessHandle(value = false)
    @ApiOperation("删除字典数据")
    @PreAuthorize("hasAuthority('system:data:remove')")
    @DeleteMapping("/{dictIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] dictIds) {
        if (!iSysDictDataService.removeByIds(Arrays.asList(dictIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    @SuccessHandle
    @PreAuthorize("hasPermission(#baseReq,'system:data:list,system:data:query')")
    @GetMapping("kv")
    public Object kv(SysDictDataVo vo) {
        List<SysDictDataVo> list = iSysDictDataService.mList(vo);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream().map(t -> {
            Map<String, String> map = new HashMap<>();
            map.put("label", t.getDictName());
            map.put("value", t.getDictValue());
            return map;
        }).collect(Collectors.toList());
    }
}
