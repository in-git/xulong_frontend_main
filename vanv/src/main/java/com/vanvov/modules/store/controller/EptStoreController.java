package com.vanvov.modules.store.controller;

import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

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
 * @description 门店控制器
 * @date 2022-12-27
 */

@Api(value = "门店控制器", tags = {"门店管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/store/store")
public class EptStoreController {
    private final IEptStoreService iEptStoreService;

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
            String name = "/" + UUID.randomUUID() + "_门店.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取门店详细信息
     */
    @ApiOperation("获取门店详细信息")
    @PreAuthorize("@ss.hasPermi('store:store:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        EptStore obj = iEptStoreService.getById(id);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + id + "]相关的门店");
        }
        return obj;
    }

    /**
     * 新增门店
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("新增门店")
    @PreAuthorize("@ss.hasPermi('store:store:add')")
    @Log(title = "门店", businessType = BusinessType.INSERT)
    @PostMapping
    public Object add(@RequestBody EptStoreVo vo) {
        if (StringUtils.isAnyBlank(vo.getStoreName(), vo.getUsername(), vo.getPassword())) {
            throw new CustomException("店名、账号、密码不能为空");
        }
        //todo  创建一个账号
        ISysUserService userService = SpringUtils.getBean(ISysUserService.class);

        if (userService.lambdaQuery().eq(SysUser::getUserName, vo.getUsername()).count() > 0) {
            throw new CustomException("[" + vo.getUsername() + "]此账号已存在");
        }
        SysUser user = new SysUser();
        user.setUserName(vo.getUsername());
        user.setNickName(vo.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(vo.getPassword()));
        if (!userService.save(user)) {
            throw new CustomException("账号创建失败");
        }

        // 设置角色
        SysUserRoleMapper roleMapper = SpringUtils.getBean(SysUserRoleMapper.class);
        SysUserRole userRole = new SysUserRole();
        // 设置为分店账号
        userRole.setUserId(user.getUserId());
        userRole.setRoleId(101L);
        if (roleMapper.insert(userRole) == 0) {
            throw new CustomException("无法为账户设定角色");
        }

        EptStore target = new EptStore();
        BeanUtils.copyProperties(vo, target);
        target.setUserId(user.getUserId());
        if (!iEptStoreService.save(target)) {
            throw new CustomException("门店添加失败");
        }
        vo.setId(target.getId());
        vo.setUserId(target.getUserId());
        return vo;
    }

    /**
     * 修改门店
     */
    @ApiOperation("修改门店")
    @PreAuthorize("@ss.hasPermi('store:store:edit')")
    @Log(title = "门店", businessType = BusinessType.UPDATE)
    @PutMapping
    public Object edit(@RequestBody EptStoreVo vo) {
        EptStore target = new EptStore();
        BeanUtils.copyProperties(vo, target);
        if (!iEptStoreService.updateById(target)) {
            throw new CustomException("门店修改失败");
        }
        return vo;
    }

    /**
     * 删除门店
     */
    @ApiOperation("删除门店")
    @PreAuthorize("@ss.hasPermi('store:store:remove')")
    @Log(title = "门店", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        if (!iEptStoreService.removeByIds(Arrays.asList(ids))) {
            throw new CustomException("门店删除失败");
        }
        return "门店删除成功";
    }
}
