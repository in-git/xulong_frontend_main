package com.vanvov.modules.common.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.fastjson2.JSONObject;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSSException;
import com.aliyun.sts20150401.Client;
import com.aliyun.sts20150401.models.AssumeRoleRequest;
import com.aliyun.sts20150401.models.AssumeRoleResponse;
import com.aliyun.sts20150401.models.AssumeRoleResponseBody;
import com.aliyun.teautil.models.RuntimeOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.ip.AddressUtils;
import com.vanvov.common.utils.paint.FontFile;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.common.utils.poi.EasyExcelStyle;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.framework.config.properties.TokenProperties;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.common.vo.AutoIdModel;
import com.vanvov.modules.fonts.domain.EptFonts;
import com.vanvov.modules.fonts.service.IEptFontsService;
import com.vanvov.modules.saas.domain.EptSaas;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.saas.service.IEptSaasService;
import com.vanvov.modules.saas.vo.EptSaasMapVo;
import com.vanvov.system.domain.SysConfig;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.mapper.SysConfigMapper;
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

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
    private final AliProperties aliProperties;
    private final TokenProperties tokenProperties;
    private final TokenService tokenService;
    private final HomeService homeService;
    private final ISysUserService iSysUserService;
    private final IEptSaasService iEptSaasService;
    private final IEptSaasMapService iEptSaasMapService;
    private final IEptFontsService iEptFontsService;
    private final AuthenticationManager provider;
    private final SysConfigMapper configMapper;

    @PreAuthorize("hasRole('admin')")
    @SuccessHandle
    @PostMapping("language")
    public Object language(@NotNull(message = "upload.unselect.file") @RequestParam("file") MultipartFile file) throws IOException {
        return homeService.parseI18n(file.getInputStream());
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
        String path = Optional.ofNullable(format).filter(StringUtils::isNotBlank).filter(t -> "ttf".equalsIgnoreCase(t) || "ttc".equalsIgnoreCase(t)).map(t -> VanvConfig.getFonts()).orElse(VanvConfig.getCommonPath());

        UUID name = UUID.randomUUID();
        File temp = FileUtils.touchFile(path, name, format);
        try {
            FileUtils.writeFile(temp.getParent(), name, format, file.getBytes());
            String relativePath = FileUtils.relativePath(temp.getPath(), VanvConfig.getProfile());
            return VanvConfig.getHttpPre() + relativePath;
        } catch (IOException e) {
            throw new CustomI18nException("io.output.error", e);
        }
    }

    @SuccessHandle
    @PostMapping("image/compress")
    public Object compress(@RequestBody JSONObject data) {
        String src = data.getString("str");
        Pattern pattern = Pattern.compile("(?<=data:image/)\\w+");
        Matcher matcher = pattern.matcher(src);
        String format = "png";
        if (matcher.find()) {
            format = matcher.group();
        }
        BufferedImage image = ImageUtils.readImageSrc(src, data.getInteger("max"));
        return image == null ? "#" : ImgUtil.toBase64DataUri(image, format);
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
            throw new CustomI18nException("sys.sign.expire");
        }
        EptSaas saas = iEptSaasService.lambdaQuery().eq(EptSaas::getSid, sid).one();
        if (saas == null) {
            throw new CustomI18nException("sys.sign.sid.not.found");
        }
        String sign;
        try {
            sign = StrUtils.sign(sid, saas.getEncrypt(), uid, timestamp);
        } catch (NoSuchAlgorithmException e) {
            throw new CustomI18nException("sys.sign.operate.error");
        }
        if (!sign.equals(tSign)) {
            throw new CustomI18nException("sys.sign.diff");
        }
        return saas;
    }

    /**
     * 注册
     */
    @SuccessHandle(false)
    @PostMapping("register")
    public Object register(@RequestBody @Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomI18nException("saas.register.param");
        }

        String sid = param.getSid();
        String uid = param.getUid();
        EptSaas saas = saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        if (iEptSaasMapService.lambdaQuery().eq(EptSaasMap::getStatus, "1").eq(EptSaasMap::getUid, uid).count() > 0) {
            return MessageUtils.message("saas.register.examine", saas.getPlatform(), param.getUid());
        }

        EptSaasMap platform = CglibBeanCopierUtils.copyProperties(param, EptSaasMap.class);
        platform.setPlatform(saas.getPlatform());
        if (iEptSaasMapService.save(platform)) {
            return MessageUtils.message("saas.register", saas.getPlatform(), param.getUid());
        }
        throw new CustomI18nException("saas.register.no", saas.getPlatform(), param.getUid());
    }

    private String saasToken(@Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomI18nException("saas.auth.param");
        }
        String sid = param.getSid();
        String uid = param.getUid();
        saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        Long deptId = iEptSaasMapService.lambdaQuery().select(EptSaasMap::getDeptId).eq(EptSaasMap::getUid, uid).oneOpt().map(EptSaasMap::getDeptId).orElse(null);
        if (deptId == null) {
            throw new CustomI18nException("saas.auth.relation.no", uid);
        }
        SysUser sysUser = iSysUserService.lambdaQuery().eq(SysUser::getDeptId, deptId).last("order by user_id limit 1").one();
        if (sysUser == null) {
            throw new CustomI18nException("saas.auth.relation.data", uid);
        }
        Authentication authentication = provider.authenticate(new UsernamePasswordAuthenticationToken(sysUser.getUserName(), sysUser.getUserName()));
        return tokenService.createToken((LoginUser) authentication.getPrincipal(), 24 * 60);
    }

    /**
     * 认证
     */
    @SuccessHandle
    @PostMapping("token")
    public Object token(@RequestBody EptSaasMapVo param) {
        return saasToken(param);
    }

    /**
     * 认证
     */
    @SuccessHandle
    @PostMapping("tToken")
    public Object tToken(@RequestBody EptSaasMapVo param) {
        String token = saasToken(param);
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("token", token);
        ajax.put("type", tokenProperties.getPrefix());
        ajax.put("expire", 24 * 60);
        return ajax;
    }

    /**
     * 认证续期
     */
    @SuccessHandle(false)
    @PostMapping("rToken")
    public Object rToken(@RequestBody @Valid EptSaasMapVo param) {
        if (param == null || StringUtils.isAnyBlank(param.getSid(), param.getUid(), param.getSign())) {
            throw new CustomI18nException("saas.auth.param");
        }
        String sid = param.getSid();
        String uid = param.getUid();
        saasCheck(sid, uid, param.getSign(), param.getTimestamp());

        Long deptId = iEptSaasMapService.lambdaQuery().select(EptSaasMap::getDeptId).eq(EptSaasMap::getUid, uid).oneOpt().map(EptSaasMap::getDeptId).orElse(null);
        if (deptId == null) {
            throw new CustomI18nException("saas.auth.relation.no", uid);
        }
        SysUser sysUser = iSysUserService.lambdaQuery().eq(SysUser::getDeptId, deptId).last("order by user_id limit 1").one();
        if (sysUser == null) {
            throw new CustomI18nException("saas.auth.relation.data", uid);
        }
        // 续期一天
        tokenService.refreshToken(tokenService.getLoginUser(ServletUtils.getRequest()), 24 * 60);

        return "SUCCESS";
    }

    /**
     * 首页统计
     */
    @SuccessHandle
    @GetMapping({"state", "state/{type}"})
    public Object homeState(@PathVariable(required = false, value = "type") String type) {
        final Set<String> strings = new HashSet<>();
        strings.add("0");
        strings.add("1");
        strings.add("2");
        return homeService.homeState(strings.contains(type) ? type : "0");
    }

    /**
     * 字体列表
     */
    @SuccessHandle
    @GetMapping("fonts")
    public Object getFonts() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser sysUser = loginUser.getUser();
        Set<String> strings = new HashSet<>();
        if (!sysUser.isAdmin()) {
            List<EptFonts> fonts = iEptFontsService.lambdaQuery().select(EptFonts::getPath).ne(EptFonts::getDeptId, sysUser.getDeptId()).list();
            strings = fonts.stream().map(EptFonts::getPath).collect(Collectors.toSet());
        }
        String http = VanvConfig.getHttpPre();
        List<Map<String, String>> list = new ArrayList<>();
        for (Map.Entry<String, FontFile> entry : ImageUtils.mFonts.entrySet()) {
            String relativePath = entry.getValue().getFile();
            if (strings.contains(relativePath)) {
                continue;
            }
            Map<String, String> obj = new HashMap<>();
            Font value = entry.getValue().getFont();
            obj.put("label", value.getFamily());
            obj.put("value", value.getFontName());
            obj.put("url", http + relativePath);

            list.add(obj);
        }
        return list;
    }

    @SuccessHandle
    @GetMapping("redirect")
    public Object redirect() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 是否局域网运行
        boolean ipv4 = "false".equals(System.getProperty("ipv4", "false"));
        // 获取IP
        String domain = System.getProperty("domain", ipv4 ? AddressUtils.getHostIp() : AddressUtils.getHostIPv4());
        return "http://" + domain + "/#/?token=" + tokenService.createToken(loginUser);
    }

    /**
     * 设置用户语言
     *
     * @param param 语言
     */
    @SuccessHandle
    @GetMapping("lang/{param}")
    public Object setUserLang(@PathVariable("param") String param) {
        String lang = Optional.ofNullable(param).orElse("en");
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        LambdaUpdateChainWrapper<SysUser> wrapper = iSysUserService.lambdaUpdate().set(SysUser::getLang, lang).eq(SysUser::getUserId, user.getUserId());
        boolean update = wrapper.update();
        if (update) {
            user.setLang(lang);
            loginUser.setUser(user);

            tokenService.refreshToken(loginUser);
        }
        return update;
    }

    /**
     * 设置用户时区
     *
     * @param param 时区
     */
    @SuccessHandle
    @GetMapping("timezone")
    public Object setUserTimezone(@RequestParam("value") String param) {
        String timezone = Optional.ofNullable(param).orElse("");
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        LambdaUpdateChainWrapper<SysUser> wrapper = iSysUserService.lambdaUpdate().set(SysUser::getTimezone, timezone).eq(SysUser::getUserId, user.getUserId());
        boolean update = wrapper.update();
        if (update) {
            user.setTimezone(timezone);
            loginUser.setUser(user);

            tokenService.refreshToken(loginUser);
        }
        return update;
    }

    /**
     * 重置 价签起始号
     */
    @SuccessHandle
    @PreAuthorize("hasRole('admin')")
    @GetMapping("auto/reset")
    public Object reAutoId(@RequestParam(required = false, name = "type") String type, @RequestParam("num") Long id) {
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, "product.record.num.tag"));
        if (config == null) {
            config = new SysConfig();
            config.setId(0L);
            config.setConfigKey("product.record.num.tag");
            config.setConfigName("电子价签产品设备编码");
            config.setConfigType("N");
            config.setConfigValue("" + (id > 0 ? (id < 9999999999L ? id : 1L) : 1));
            config.setCreateBy("admin");
            return configMapper.insert(config) > 0;
        } else {
            config.setConfigValue("" + id);
            return configMapper.updateById(config) > 0;
        }
    }

    /**
     * ID自动
     **/
    @PreAuthorize("hasRole('admin')")
    @GetMapping("auto/id")
    public void autoId(@RequestParam("model") Integer model, @RequestParam("count") Integer count, HttpServletResponse resp) {
        if (model == null || count == null) throw new CustomI18nException();

        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, "product.record.num.tag"));
        if (config == null || !StrUtils.isInteger(config.getConfigValue())) throw new CustomI18nException();

        long index = Long.parseLong(config.getConfigValue());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
        LocalDate now = LocalDate.now();
        String prefix = now.format(formatter).substring(3) + String.format("%03d", model);

        List<AutoIdModel> data = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            AutoIdModel t = new AutoIdModel();
            t.setTagCode(prefix + String.format("%010d", index + i));
            data.add(t);
        }

        Map<String, WriteCellStyle> styles = EasyExcelStyle.getStyles();
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(styles.get("header"), styles.get("data"));
        try (OutputStream out = resp.getOutputStream()) {
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("电子价签编码" + prefix + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            EasyExcel.write(out, AutoIdModel.class).registerWriteHandler(horizontalCellStyleStrategy).sheet("Sheet").doWrite(data);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
        config.setConfigValue("" + (index + data.size()));
        configMapper.updateById(config);
    }

    @SuccessHandle
    @GetMapping("sts/token")
    public Object ossStsToken() throws Exception {
        Client aliSts = SpringUtils.getBean("aliSts");
        AssumeRoleRequest assumeRoleRequest = new AssumeRoleRequest();
        assumeRoleRequest.setRoleArn("acs:ram::1982758195387303:role/oss")
                .setRoleSessionName("sts_browser@9527")
                .setPolicy("{\"Statement\": [{\"Action\": [\"*\"],\"Effect\": \"Allow\",\"Resource\": [\"acs:oss:*:*:esltop\"]}],\"Version\":\"1\"}");
        RuntimeOptions runtimeOptions = new RuntimeOptions();

        try {
            String endpoint = aliProperties.getStsEndpoint();
            AssumeRoleResponse role = aliSts.assumeRoleWithOptions(assumeRoleRequest, runtimeOptions);
            AssumeRoleResponseBody.AssumeRoleResponseBodyCredentials credentials = role.getBody().getCredentials();
            Map<String, String> object = new HashMap<>();
            object.put("region", endpoint.split("\\.")[1]);
            object.put("bucket", aliProperties.getBucket());
            object.put("accessKeyId", credentials.getAccessKeyId());
            object.put("accessKeySecret", credentials.getAccessKeySecret());
            object.put("stsToken", credentials.getSecurityToken());

            return object;
        } catch (OSSException | ClientException e) {
            log.error("OSS  STS", e);
            throw new CustomTipsException(e.getMessage());
        }
    }
}