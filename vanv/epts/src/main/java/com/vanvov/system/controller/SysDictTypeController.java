package com.vanvov.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysDictType;
import com.vanvov.system.service.ISysDictTypeService;
import com.vanvov.system.vo.SysDictTypeVo;
import io.swagger.annotations.Api;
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
 * @description 字典类型控制器
 * @date 2024-07-09
 */

@Api(value = "字典类型控制器", tags = {"字典类型管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/dict/type")
public class SysDictTypeController {
    private final ISysDictTypeService iSysDictTypeService;

    /**
     * 查询字典类型
     */
    @PreAuthorize("hasPermission(#baseReq,'system:type:list,system:type:query')")
    @GetMapping("/list")
    public Object list(SysDictTypeVo param) {
        IPage<SysDictTypeVo> iPage = iSysDictTypeService.mListPage(param);
        Map<String, Object> resp = new HashMap<>();
        resp.put("msg", "SUCCESS");
        resp.put("total", (int) iPage.getTotal());
        resp.put("rows", iPage.getRecords());
        resp.put("code", HttpStatus.OK.value());
        return resp;
    }

    /**
     * 获取字典类型详细信息
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:type:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("id") Long id) {
        SysDictType obj = iSysDictTypeService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        return obj;
    }

    /**
     * 新增字典类型
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:type:add')")
    @PostMapping
    public Object add(@RequestBody SysDictTypeVo vo) {
        if (!iSysDictTypeService.addVo(vo, SysDictType.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改字典类型
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:type:edit')")
    @PutMapping
    public Object edit(@RequestBody SysDictTypeVo vo) {
        if (!iSysDictTypeService.editVo(vo, SysDictType.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除字典类型
     */
    @SuccessHandle(value = false)
    @PreAuthorize("hasAuthority('system:type:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) {
        if (!iSysDictTypeService.removeByIds(Arrays.asList(ids))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    @SuccessHandle
    @PreAuthorize("hasPermission(#baseReq,'system:type:list,system:type:query')")
    @GetMapping("kv")
    public Object kv(SysDictTypeVo vo) {
        List<SysDictTypeVo> list = iSysDictTypeService.mList(vo);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream().map(t -> {
            Map<String, String> map = new HashMap<>();
            map.put("label", t.getDictName());
            map.put("value", t.getDictType());
            return map;
        }).collect(Collectors.toList());
    }
}
