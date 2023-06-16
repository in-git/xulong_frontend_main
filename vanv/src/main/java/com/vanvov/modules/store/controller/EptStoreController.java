package com.vanvov.modules.store.controller;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 门店控制器
 * @date 2022-12-27
 */

@Api(value = "门店控制器", tags = {"门店管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/store/store")
public class EptStoreController {
    private final IEptStoreService iEptStoreService;
    private final TokenService tokenService;

    /**
     * 查询门店
     */
    @ApiOperation("查询门店")
    @PreAuthorize("@ss.hasPermi('store:store:list')")
    @GetMapping("/list")
    public Object list(EptStoreVo param) {
        return iEptStoreService.mListPage(param);
    }

    /**
     * 导出门店
     */
    @ApiOperation("导出门店")
    @PreAuthorize("@ss.hasPermi('store:store:export')")
    @GetMapping("/export")
    public Object export(EptStoreVo param) {
        List<EptStoreVo> list = iEptStoreService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptStoreVo.class, "门店", null);
            String name = UUID.randomUUID() + "_门店.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error", e);
        }
    }

    /**
     * 获取门店详细信息
     */
    @ApiOperation("获取门店详细信息")
    @PreAuthorize("@ss.hasPermi('store:store:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("id") Long id) {
        EptStore obj = iEptStoreService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        return obj;
    }

    /**
     * 新增门店
     */
    @ApiOperation("新增门店")
    @PreAuthorize("@ss.hasPermi('store:store:add')")
    @PostMapping
    public Object add(@RequestBody EptStoreVo vo) {
        return iEptStoreService.createStoreAccount(vo, false);
    }

    /**
     * 修改门店
     */
    @ApiOperation("修改门店")
    @PreAuthorize("@ss.hasPermi('store:store:edit')")
    @PutMapping
    public Object edit(@RequestBody EptStoreVo vo) {
        if (!iEptStoreService.updateStoreAccount(vo)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除门店
     */
    @ApiOperation("删除门店")
    @PreAuthorize("@ss.hasPermi('store:store:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) {
        if (!iEptStoreService.destroyStoreAccount(Arrays.asList(ids))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    @ApiOperation("子门店列表")
    @PreAuthorize("@ss.hasPermi('store:store:list')")
    @GetMapping("/options")
    public Object options(HttpServletRequest request) {
        Long id = tokenService.getLoginUser(request).getUser().getDeptId();
        List<EptStore> list = iEptStoreService.lambdaQuery().select(EptStore::getId, EptStore::getStoreName).eq(EptStore::getParentId, id).list();
        if (list.size() == 0) return "[]";
        return list.stream().map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("label", t.getStoreName());
            m.put("value", t.getId());
            return m;
        }).collect(Collectors.toList());
    }
}