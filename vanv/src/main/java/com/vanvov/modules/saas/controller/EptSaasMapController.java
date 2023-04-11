package com.vanvov.modules.saas.controller;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * @author vanv
 * @version 1.0
 * @description 平台注册信息控制器
 * @date 2023-04-06
 */

@Api(value = "平台注册信息控制器", tags = {"平台注册信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/saas/map")
public class EptSaasMapController {
    private final IEptSaasMapService iEptSaasMapService;

    /**
     * 激活注册
     */
    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle(1)
    @PostMapping("active")
    public Object active(@RequestBody @Valid EptSaasMapVo param) {
        return iEptSaasMapService.active(param);
    }

    /**
     * 查询平台注册信息
     */
    @ApiOperation("查询平台注册信息")
    //@PreAuthorize("@ss.hasPermi('saas:map:list')")
    @GetMapping("/list")
    public Object list(EptSaasMapVo param) {
        return iEptSaasMapService.mListPage(param);
    }

    /**
     * 导出平台注册信息
     */
    @ApiOperation("导出平台注册信息")
    @PreAuthorize("@ss.hasPermi('saas:map:export')")
    @GetMapping("/export")
    public Object export(EptSaasMapVo param) {
        List<EptSaasMapVo> list = iEptSaasMapService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptSaasMapVo.class, "平台注册信息", null);
            String name = "/" + UUID.randomUUID() + "_平台注册信息.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("平台注册信息数据导出失败");
        }
    }

    /**
     * 获取平台注册信息详细信息
     */
    @ApiOperation("获取平台注册信息详细信息")
    @PreAuthorize("@ss.hasPermi('saas:map:query')")
    @GetMapping("/{uid}")
    public Object getInfo(@NotNull(message = "id not be null") @PathVariable("uid") String uid) {
        EptSaasMap obj = iEptSaasMapService.getById(uid);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + uid + "]相关的平台注册信息");
        }
        return obj;
    }

    /**
     * 新增平台注册信息
     */
    @ApiOperation("新增平台注册信息")
    @PreAuthorize("@ss.hasPermi('saas:map:add')")
    @PostMapping
    public Object add(@RequestBody EptSaasMapVo vo) {
        if (!iEptSaasMapService.addVo(vo, EptSaasMap.class)) {
            throw new CustomException("平台注册信息add failed");
        }
        return vo;
    }

    /**
     * 修改平台注册信息
     */
    @ApiOperation("修改平台注册信息")
    @PreAuthorize("@ss.hasPermi('saas:map:edit')")
    @PutMapping
    public Object edit(@RequestBody EptSaasMapVo vo) {
        if (!iEptSaasMapService.editVo(vo, EptSaasMap.class)) {
            throw new CustomException("平台注册信息修改失败");
        }
        return vo;
    }

    /**
     * 删除平台注册信息
     */
    @ApiOperation("删除平台注册信息")
    @PreAuthorize("@ss.hasPermi('saas:map:remove')")
    @DeleteMapping("/{uids}")
    public Object remove(@NotEmpty(message = "id not be null") @PathVariable String[] uids) {
        if (!iEptSaasMapService.removeByIds(Arrays.asList(uids))) {
            throw new CustomException("平台注册信息删除失败");
        }
        return "平台注册信息删除成功";
    }
}