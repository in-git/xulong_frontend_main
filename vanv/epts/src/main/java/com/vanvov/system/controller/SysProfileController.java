package com.vanvov.system.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONPath;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.ResourcePaths;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysMenuService;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.service.ISysUserService;
import com.vanvov.system.vo.SysMenuVo;
import com.vanvov.system.vo.SysUserVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 个人信息 业务处理
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController {
    private final VanvConfig config;
    private final ISysRoleService iSysRoleService;
    private final ISysUserService iSysUserService;
    private final TokenService tokenservice;
    private final ISysMenuService iSysMenuService;
    private final IEptStoreService iEptStoreService;
    private final IEptSaasMapService iEptSaasMapService;

    /**
     * 个人信息
     */
    @SuccessHandle
    @GetMapping
    public Object profile() {
        LoginUser loginUser = tokenservice.getLoginUser(ServletUtils.getRequest());
        SysUser sysUser = loginUser.getUser();
        Map<String, Object> ajax = new HashMap<>();
        SysUserVo target = new SysUserVo();
        CglibBeanCopierUtils.copyProperties(sysUser, target);
        Object jo = JSON.toJSON(target);
        // 门店用户
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptStore::getStoreNo).eq(EptStore::getId, sysUser.getDeptId());
            JSONPath.set(jo, "$.storeNo", iEptStoreService.getOneOpt(wrapper).map(EptStore::getStoreNo).orElse(null));
            LambdaQueryWrapper<EptSaasMap> queryWrapper = new LambdaQueryWrapper<>();
            // 标识
            queryWrapper.select(EptSaasMap::getPlatform).eq(EptSaasMap::getDeptId, sysUser.getDeptId());
            JSONPath.set(jo, "$.platform", iEptSaasMapService.getOneOpt(queryWrapper).map(EptSaasMap::getPlatform).orElse("SUNLUX"));
        }

        ajax.put("user", jo);
        ajax.put("roleGroup", iSysRoleService.selectRolesByUserId(sysUser.getUserId(), stream -> stream.map(SysRole::getRoleName).distinct().collect(Collectors.joining(","))));
        ajax.put("menus", iSysMenuService.buildMenuTreeSelect(iSysMenuService.mList(new SysMenuVo())));
        ajax.put("oss", config.isOss());
        ajax.put("paths", config.isOss() ? ResourcePaths.paths() : Collections.EMPTY_MAP);
        return ajax;
    }

    /**
     * 修改用户
     */
    @SuccessHandle
    @PutMapping
    public Object updateProfile(@RequestBody SysUserVo vo) {
        iSysUserService.checkPhoneEmailUnique(vo);
        if (iSysUserService.updateById(CglibBeanCopierUtils.copyProperties(vo, SysUser.class))) {
            // 更新缓存用户信息
            LoginUser loginUser = tokenservice.getLoginUser(ServletUtils.getRequest());
            loginUser.getUser().setNickName(vo.getNickName());
            loginUser.getUser().setTelephone(vo.getTelephone());
            loginUser.getUser().setEmail(vo.getEmail());
            loginUser.getUser().setSex(vo.getSex());
            tokenservice.setLoginUser(loginUser);
            return vo;
        }
        throw new CustomI18nException();
    }

    /**
     * 重置密码
     */
    @SuccessHandle
    @PutMapping("/updatePwd")
    public Object updatePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = tokenservice.getLoginUser(ServletUtils.getRequest());
        String password = loginUser.getUser().getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            throw new CustomI18nException("user.pwd.update.not.match");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return newPassword;
        }

        String encryptPassword = SecurityUtils.encryptPassword(newPassword);
        // 用户密码
        loginUser.getUser().setPassword(encryptPassword);
        LambdaUpdateChainWrapper<SysUser> wrapper = iSysUserService.lambdaUpdate();
        wrapper.set(SysUser::getPassword, encryptPassword).eq(SysUser::getUserName, loginUser.getUsername());
        if (wrapper.update()) {
            tokenservice.setLoginUser(loginUser);
            return newPassword;
        }
        throw new CustomI18nException("user.pwd.update.failed");
    }

    /**
     * 头像上传
     */
    @SuccessHandle
    @PostMapping("/avatar")
    public Object avatar(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new CustomI18nException("io.output.error");

        LoginUser loginUser = tokenservice.getLoginUser(ServletUtils.getRequest());

        String format = "png";
        String rename = RandomStringUtils.randomAlphabetic(10);
        String filename = rename + "." + format;
        FileUtils.writeFile(VanvConfig.getAvatarPath(), rename, format, file.getBytes());
        String avatar = VanvConfig.getHttpPre() + FileUtils.relativePath(VanvConfig.getAvatarPath(), VanvConfig.getProfile()) + "/" + filename;
        // 用户头像
        loginUser.getUser().setAvatar(avatar);

        LambdaUpdateChainWrapper<SysUser> wrapper = iSysUserService.lambdaUpdate();
        wrapper.set(SysUser::getAvatar, avatar).eq(SysUser::getUserName, loginUser.getUsername());
        if (wrapper.update()) {
            tokenservice.setLoginUser(loginUser);
            return avatar;
        }
        throw new CustomI18nException();
    }
}