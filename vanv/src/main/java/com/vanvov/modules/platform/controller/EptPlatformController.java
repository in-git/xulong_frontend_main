package com.vanvov.modules.platform.controller;

import com.alibaba.fastjson.JSON;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.platform.domain.EptPlatform;
import com.vanvov.modules.platform.service.IEptPlatformService;
import com.vanvov.modules.platform.vo.EptPlatformVo;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 平台注册信息控制器
 * @date 2023-04-04
 */

@Api(value = "平台注册信息控制器", tags = {"平台注册信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/platform/platform")
public class EptPlatformController {
    private final IEptPlatformService iEptPlatformService;
    private final IEptStoreService storeService;
    private final IEptGoodsFieldService goodsFieldService;

    /**
     * 激活注册
     */
    @SuccessHandle(1)
    @PostMapping("active")
    public Object active(@RequestBody @Valid EptPlatformVo param) {
        if (iEptPlatformService.lambdaQuery().eq(EptPlatform::getStatus, "1").eq(EptPlatform::getId, param.getId()).count() == 0) {
            throw new CustomException("[" + param.getUid() + "] 不在待激活列表中.");
        }
        String platform = StringUtils.isBlank(param.getPlatform()) ? "NOT" : param.getPlatform();

        EptStoreVo vo = new EptStoreVo();
        vo.setStoreName(param.getUid());
        vo.setStoreManager(platform);
        vo.setUsername(param.getUid());
        vo.setPassword(param.getUid());

        EptStoreVo storeVo = storeService.createStoreAccount(vo);
        Long id = storeVo.getUserId();
        if (!iEptPlatformService.lambdaUpdate().set(EptPlatform::getUserId, id).set(EptPlatform::getStatus, "0").eq(EptPlatform::getId, param.getId()).update()) {
            storeService.destroyStoreAccount(List.of(id));
            throw new CustomException("[" + param.getUid() + "]激活失败");
        }
        // 扩展属性
        if (StringUtils.isNotBlank(param.getExtendParams())) {
            List<EptGoodsField> list = JSON.parseObject(param.getExtendParams()).entrySet().stream().filter(t -> StringUtils.isNotBlank(t.getKey())).filter(t -> StringUtils.isNotBlank((String) t.getValue())).map(t -> {
                EptGoodsField field = new EptGoodsField();
                field.setDeptId(storeVo.getId());
                field.setFieldCode(t.getKey());
                field.setFieldName((String) t.getValue());
                return field;
            }).collect(Collectors.toList());
            // 添加扩展字段
            goodsFieldService.saveBatch(list);
        }

        return "SUCCESS";
    }

    /**
     * 查询平台注册信息
     */
    @ApiOperation("查询平台注册信息")
    //@PreAuthorize("@ss.hasPermi('platform:platform:list')")
    @GetMapping("/list")
    public Object list(EptPlatformVo param) {
        // todo 根据指定商户过滤
        return iEptPlatformService.mListPage(param);
    }

    /**
     * 导出平台注册信息
     */
    @ApiOperation("导出平台注册信息")
    @PreAuthorize("@ss.hasPermi('platform:platform:export')")
    @GetMapping("/export")
    public Object export(EptPlatformVo param) {
        List<EptPlatformVo> list = iEptPlatformService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptPlatformVo.class, "平台注册信息", null);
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
    @PreAuthorize("@ss.hasPermi('platform:platform:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        EptPlatform obj = iEptPlatformService.getById(id);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + id + "]相关的平台注册信息");
        }
        return obj;
    }

    /**
     * 新增平台注册信息
     */
    @ApiOperation("新增平台注册信息")
    @PreAuthorize("@ss.hasPermi('platform:platform:add')")
    @PostMapping
    public Object add(@RequestBody EptPlatformVo vo) {
        if (!iEptPlatformService.addVo(vo, EptPlatform.class)) {
            throw new CustomException("平台注册信息添加失败");
        }
        return vo;
    }

    /**
     * 修改平台注册信息
     */
    @ApiOperation("修改平台注册信息")
    @PreAuthorize("@ss.hasPermi('platform:platform:edit')")
    @PutMapping
    public Object edit(@RequestBody EptPlatformVo vo) {
        if (!iEptPlatformService.editVo(vo, EptPlatform.class)) {
            throw new CustomException("平台注册信息修改失败");
        }
        return vo;
    }

    /**
     * 删除平台注册信息
     */
    @ApiOperation("删除平台注册信息")
    @PreAuthorize("@ss.hasPermi('platform:platform:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        if (!iEptPlatformService.removeByIds(Arrays.asList(ids))) {
            throw new CustomException("平台注册信息删除失败");
        }
        return "平台注册信息删除成功";
    }
}
