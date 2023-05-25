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
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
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
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.*;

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
    private final ISysUserService iSysUserService;
    private final IEptSaasService iEptSaasService;
    private final IEptSaasMapService iEptSaasMapService;
    @Resource
    private AuthenticationManager manager;

    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle
    @PostMapping("language")
    public Object language(@NotNull(message = "file unable null") @RequestParam("file") MultipartFile file) throws IOException {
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

    private EptSaas saasCheck(String sid, String uid, String tSign, long timestamp) {
        if (System.currentTimeMillis() - 15 * 60 * 1000 > timestamp) {
            throw new CustomException("AUTH ERROR: SING_EX");
        }
        EptSaas saas = iEptSaasService.lambdaQuery().eq(EptSaas::getSid, sid).one();
        if (saas == null) {
            throw new CustomException("AUTH ERROR: NOT FOUND");
        }
        String sign;
        try {
            sign = StrUtils.sign(sid, saas.getEncrypt(), uid, timestamp);
        } catch (NoSuchAlgorithmException e) {
            throw new CustomException("AUTH ERROR: SIGN_CR");
        }
        if (!sign.equals(tSign)) {
            throw new CustomException("AUTH ERROR: SIGN_EQ");
        }
        return saas;
    }

    /**
     * 注册
     */
    @SuccessHandle(1)
    @PostMapping("register")
    public Object register(@RequestBody @Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomException("登记失败[sid/uid/sign NULL]");
        }
        String sid = param.getSid();
        String uid = param.getUid();
        EptSaas saas = saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        if (iEptSaasMapService.lambdaQuery().eq(EptSaasMap::getStatus, "1").eq(EptSaasMap::getUid, uid).count() > 0) {
            return "来自[" + saas.getPlatform() + "] 的 [" + uid + "]审核中...";
        }

        EptSaasMap platform = CglibBeanCopierUtils.copyProperties(param, EptSaasMap.class);
        platform.setPlatform(saas.getPlatform());
        if (iEptSaasMapService.save(platform)) {
            return "来自[" + saas.getPlatform() + "] 的 [" + param.getUid() + "]登记成功";
        }
        throw new CustomException("来自[" + saas.getPlatform() + "] 的 [" + param.getUid() + "]登记失败");
    }

    /**
     * 认证
     */
    @SuccessHandle
    @PostMapping("token")
    public Object token(@RequestBody @Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomException("认证失败[sid/uid/sign NULL]");
        }
        String sid = param.getSid();
        String uid = param.getUid();
        saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        Long userId = iEptSaasMapService.lambdaQuery().select(EptSaasMap::getUserId).eq(EptSaasMap::getUid, uid).oneOpt().map(EptSaasMap::getUserId).orElse(null);
        if (userId == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的账户");
        }
        SysUser sysUser = iSysUserService.getById(userId);
        if (sysUser == null) {
            throw new CustomException("没有找到与[" + uid + "]关联的用户的信息");
        }
        Authentication authentication = manager.authenticate(new UsernamePasswordAuthenticationToken(sysUser.getUserName(), sysUser.getUserName()));
        return tokenService.createToken((LoginUser) authentication.getPrincipal(), 24 * 60);
    }

    /**
     * 认证续期
     */
    @SuccessHandle(1)
    @PostMapping("rToken")
    public Object rToken(@RequestBody @Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomException("认证失败[sid/uid/sign NULL]");
        }
        String sid = param.getSid();
        String uid = param.getUid();
        saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        Long userId = iEptSaasMapService.lambdaQuery().select(EptSaasMap::getUserId).eq(EptSaasMap::getUid, uid).oneOpt().map(EptSaasMap::getUserId).orElse(null);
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
     * 字体列表
     */
    @SuccessHandle
    @GetMapping("fonts")
    public Object getFonts() {
        File dir = new File(VanvConfig.getProfile() + "/fonts");
        if (!dir.exists()) {
            return "[]";
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return "[]";
        }
        List<Map<String, String>> list = new ArrayList<>();
        String str = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + "/fonts/";
        for (Map.Entry<String, Font> entry : ImageUtils.mFonts.entrySet()) {
            Map<String, String> obj = new HashMap<>();
            Font value = entry.getValue();
            obj.put("label", value.getFamily());
            obj.put("value", value.getFontName());
            obj.put("url", str + entry.getKey());

            list.add(obj);
        }
        return list;
    }

    @SuccessHandle
    @GetMapping("redirect")
    public Object redirect() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        return "http://sunlux.cn/#/login?token=" + tokenService.createToken(loginUser);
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