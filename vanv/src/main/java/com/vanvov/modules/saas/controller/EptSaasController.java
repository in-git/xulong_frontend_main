package com.vanvov.modules.saas.controller;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * @author vanv
 * @version 1.0
 * @description saas平台信息控制器
 * @date 2023-04-06
 */

@Api(value = "saas平台信息控制器", tags = {"saas平台信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/saas/saas")
public class EptSaasController {
    private final IEptSaasService iEptSaasService;

    /**
     * 查询saas平台信息
     */
    @ApiOperation("查询saas平台信息")
    @PreAuthorize("hasAuthority('saas:saas:list')")
    @GetMapping("/list")
    public Object list(EptSaasVo param) {
        return iEptSaasService.mListPage(param);
    }

    /**
     * 导出saas平台信息
     */
    @ApiOperation("导出saas平台信息")
    @PreAuthorize("hasAuthority('saas:saas:export')")
    @GetMapping("/export")
    public Object export(EptSaasVo param) {
        List<EptSaasVo> list = iEptSaasService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptSaasVo.class, "saas平台信息", null);
            String name = "/" + UUID.randomUUID() + "_saas平台信息.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取saas平台信息详细信息
     */
    @ApiOperation("获取saas平台信息详细信息")
    @PreAuthorize("hasAuthority('saas:saas:query')")
    @GetMapping("/{sid}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("sid") String sid) {
        EptSaas obj = iEptSaasService.getById(sid);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", sid);
        }
        return obj;
    }

    /**
     * 新增saas平台信息
     */
    @ApiOperation("新增saas平台信息")
    @PreAuthorize("hasAuthority('saas:saas:add')")
    @PostMapping
    public Object add(@RequestBody EptSaasVo vo) {
        if (!iEptSaasService.addVo(vo, EptSaas.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改saas平台信息
     */
    @ApiOperation("修改saas平台信息")
    @PreAuthorize("hasAuthority('saas:saas:edit')")
    @PutMapping
    public Object edit(@RequestBody EptSaasVo vo) {
        if (!iEptSaasService.editVo(vo, EptSaas.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除saas平台信息
     */
    @ApiOperation("删除saas平台信息")
    @PreAuthorize("hasAuthority('saas:saas:remove')")
    @DeleteMapping("/{sids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable String[] sids) {
        if (!iEptSaasService.removeByIds(Arrays.asList(sids))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 创建第三方平台
     *
     * @param saas 平台标识
     */
    @ApiOperation("验证平台唯一标识符")
    @PreAuthorize("hasAuthority('admin')")
    @PostMapping("/create")
    public Object create(@RequestBody @Validated EptSaasVo saas) {
        if (iEptSaasService.lambdaQuery().eq(EptSaas::getPlatform, saas.getPlatform()).count() > 0) {
            throw new CustomI18nException("saas.platform.exists", saas.getPlatform());
        }
        String sid = RandomStringUtils.random(32, true, true).toLowerCase();
        saas.setSid(sid);
        try {
            saas.setEncrypt(StrUtils.sidEncrypt(sid, saas.getPlatform()));
        } catch (NoSuchAlgorithmException e) {
            throw new CustomI18nException(e);
        }
        if (iEptSaasService.addVo(saas, EptSaas.class)) {
            return saas;
        }
        throw new CustomI18nException();
    }
}
