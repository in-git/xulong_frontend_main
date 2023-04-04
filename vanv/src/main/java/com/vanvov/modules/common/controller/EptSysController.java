package com.vanvov.modules.common.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.platform.domain.EptPlatform;
import com.vanvov.modules.platform.service.IEptPlatformService;
import com.vanvov.modules.platform.vo.EptPlatformVo;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 系统接口
 * @date 2022/12/16
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/sys/api")
public class EptSysController {
    private final TokenService tokenService;
    private final HomeService homeService;
    private final RedisCacheService redisCacheService;
    private final IEptPlatformService iEptPlatformService;
    private final ISysUserService iSysUserService;
    @Resource
    private AuthenticationManager authenticationManager;

    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle
    @PostMapping("language")
    public Object language(@NotNull(message = "file unable null") MultipartFile file) throws IOException {
        return homeService.parseLanguage(file.getInputStream());
    }

    /**
     * 通用上传接口
     *
     * @param file 文件
     */
    @SuccessHandle
    @PostMapping("upload")
    public Object uploadFile(@NotNull MultipartFile file) {
        // 文件名称
        String format = FileUtils.suffixName(file);
        UUID name = UUID.randomUUID();
        File temp = FileUtils.touchFile(VanvConfig.getCommonPath(), name, format);
        try {
            FileUtils.writeFile(temp.getParent(), name, format, file.getBytes());
            String relativePath = FileUtils.relativePath(temp.getPath(), VanvConfig.getProfile());
            return VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
        } catch (IOException e) {
            throw new CustomI18nException("upload.file.error", e);
        }
    }

    /**
     * 图像抖动
     *
     * @param data json
     */
    @SuccessHandle
    @PostMapping("floyd")
    public Object floydView(@RequestBody JSONObject data) {
        if (data == null || data.isEmpty() || StringUtils.isBlank(data.getString("str"))) {
            log.error("upload data not be null");
            return "#";
        }
        // 最大允许的大小
        BufferedImage image = ImageUtils.readImageSrc(data.getString("str"), 800);
        // 抖动颜色
        ShakeRGB.ShakeColor color = ShakeRGB.findShakeColor(data.getString("color"));
        int width = Optional.ofNullable(data.getInteger("width")).orElse(image.getWidth());
        int height = Optional.ofNullable(data.getInteger("height")).orElse(image.getHeight());
        // 图片缩放
        image = ImageUtils.imageScale(image, width, height);
        // 抖动
        BufferedImage cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        ShakeRGB.floydSteinberg(image, cache, color);
        return ImgUtil.toBase64DataUri(cache, "bmp");
    }

    /**
     * 注册
     */
    @SuccessHandle(1)
    @PostMapping("register")
    public Object register(@RequestBody @Valid EptPlatformVo param) {
        if (iEptPlatformService.lambdaQuery().eq(EptPlatform::getStatus, "1").eq(EptPlatform::getUid, param.getUid()).count() > 0) {
            return "来自[" + param.getPlatform() + "] 的 [" + param.getUid() + "]审核中...";
        }
        EptPlatform platform = CglibBeanCopierUtils.copyProperties(param, EptPlatform.class);
        if (iEptPlatformService.save(platform)) {
            return "来自[" + param.getPlatform() + "] 的 [" + param.getUid() + "]登记成功";
        }
        throw new CustomException("来自[" + param.getPlatform() + "] 的 [" + param.getUid() + "]登记失败");
    }

    /**
     * 认证
     *
     * @param uid 用户uid
     */
    @SuccessHandle
    @PostMapping("token")
    public Object token(@RequestParam("uid") String uid) {
        if (StringUtils.isBlank(uid)) {
            throw new CustomException("uid不能为空!");
        }
        Long userId = iEptPlatformService.lambdaQuery().select(EptPlatform::getUserId).eq(EptPlatform::getUid, uid).oneOpt().map(EptPlatform::getUserId).orElse(null);
        if (userId == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的账户");
        }
        SysUser sysUser = iSysUserService.getById(userId);
        if (sysUser == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的用户的信息");
        }
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(sysUser.getUserName(), sysUser.getUserName()));
        // 创建有效期为一天的token
        return tokenService.createToken((LoginUser) authentication.getPrincipal(), 24 * 60);
    }

    /**
     * 认证续期
     *
     * @param uid 用户uid
     */
    @SuccessHandle(1)
    @PostMapping("rToken")
    public Object rToken(@RequestParam("uid") String uid) {
        if (StringUtils.isBlank(uid)) {
            throw new CustomException("uid不能为空!");
        }
        Long userId = iEptPlatformService.lambdaQuery().select(EptPlatform::getUserId).eq(EptPlatform::getUid, uid).oneOpt().map(EptPlatform::getUserId).orElse(null);
        if (userId == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的账户");
        }
        SysUser sysUser = iSysUserService.getById(userId);
        if (sysUser == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的用户的信息");
        }
        // 续期一天
        tokenService.refreshToken(tokenService.getLoginUser(ServletUtils.getRequest()), 24 * 60);

        return "SUCCESS";
    }

    /**
     * 首页统计
     */
    @SuccessHandle
    @GetMapping("state")
    public Object homeState() {
        return homeService.homeState();
    }

    /**
     * @param keyword 键
     */
    @SuccessHandle
    @GetMapping("redis")
    public Object getRedis(String keyword) {
        if (StringUtils.isBlank(keyword)) return "";
        String value = redisCacheService.getObjectCache(RedisKey.CLIENT_REDIS + keyword);
        return value == null ? "" : value;
    }

    /**
     * @param keyword 键
     */
    @SuccessHandle
    @GetMapping("redis/{keyword}")
    public Object delRedis(@PathVariable("keyword") String keyword) {
        if (StringUtils.isBlank(keyword)) return false;
        redisCacheService.deleteObject(RedisKey.CLIENT_REDIS + keyword);
        return true;
    }

    /**
     * @param object 内容
     */
    @SuccessHandle
    @PostMapping("redis")
    public Object setRedis(@RequestBody JSONObject object) {
        String keyword = object.getString("keyword");
        if (StringUtils.isBlank(keyword)) return false;
        redisCacheService.setObjectCache(RedisKey.CLIENT_REDIS + keyword, object.getString("content"));
        return true;
    }
}