package com.vanvov.modules.saas.controller;

import com.alibaba.fastjson.JSON;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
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
 * @date 2023-04-06
 */

@Api(value = "平台注册信息控制器", tags = {"平台注册信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/saas/map")
public class EptSaasMapController {
    private final IEptSaasMapService iEptSaasMapService;
    private final IEptStoreService storeService;
    private final IEptGoodsFieldService goodsFieldService;

    /**
     * 激活注册
     */
    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle(1)
    @PostMapping("active")
    public Object active(@RequestBody @Valid EptSaasMapVo param) {
        if (iEptSaasMapService.lambdaQuery().eq(EptSaasMap::getStatus, "1").eq(EptSaasMap::getUid, param.getUid()).count() == 0) {
            throw new CustomException("[" + param.getUid() + "] 不在待激活列表中.");
        }
        String platform = StringUtils.isBlank(param.getPlatform()) ? "NOT" : param.getPlatform();

        EptStoreVo vo = new EptStoreVo();
        vo.setStoreName(param.getUid());
        vo.setStoreManager(platform);
        vo.setUsername(param.getUid());
        vo.setPassword(param.getUid());

        EptStoreVo storeVo = storeService.createStoreAccount(vo, true);
        Long id = storeVo.getUserId();
        if (!iEptSaasMapService.lambdaUpdate().set(EptSaasMap::getUserId, id).set(EptSaasMap::getStatus, "0").eq(EptSaasMap::getUid, param.getUid()).update()) {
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
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("uid") String uid) {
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
            throw new CustomException("平台注册信息添加失败");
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
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable String[] uids) {
        if (!iEptSaasMapService.removeByIds(Arrays.asList(uids))) {
            throw new CustomException("平台注册信息删除失败");
        }
        return "平台注册信息删除成功";
    }
}
