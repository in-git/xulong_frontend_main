package com.vanvov.modules.common.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
    private final HomeService homeService;

    private final LanguageISO languageISO;

    private final RedisCacheService redisCacheService;

    @PreAuthorize("@ss.hasPermi('admin')")
    @SuccessHandle
    @PostMapping("language")
    public Object language(@NotNull(message = "file unable null") MultipartFile file) throws IOException {
        // 标准映射名
        Map<String, String> iso = languageISO.getISOList();
        // 标记存储标准名的index
        Map<Integer, String> isoIndex = new HashMap<>();
        // 存储结果
        Map<String, Map<String, Map<String, String>>> res = new HashMap<>();
        // 语言映射
        List<Map<String, String>> mLang = new ArrayList<>();

        String preURL = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;

        EasyExcel.read(file.getInputStream()).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invoke(Map<Integer, String> t, AnalysisContext context) {
                // 共列
                int size = t.size();
                // 从中文开始读取
                for (int i = 1; i < size; i++) {
                    // 以列作为键名
                    String column;
                    if (isoIndex.containsKey(i)) {
                        column = isoIndex.get(i);
                    } else {
                        column = String.format("lg_%d", i + 1);
                    }
                    // 空列
                    if (!res.containsKey(column)) continue;
                    // 语言所在的key
                    Map<String, Map<String, String>> lang = res.get(column);
                    // 读取所在模块(第一列)
                    String module = t.get(0);
                    // 语言中的模块
                    Map<String, String> mModule;
                    if (lang.containsKey(module)) {
                        mModule = lang.get(module);
                    } else {
                        mModule = new HashMap<>();
                        lang.put(module, mModule);
                    }
                    // 中文做key
                    mModule.put(t.get(1), t.get(i));
                }
            }

            @SneakyThrows
            @Override
            public void doAfterAllAnalysed(AnalysisContext analysisContext) {
                String dir = VanvConfig.getLanguagePath();
                BufferedOutputStream out;
                for (Map.Entry<String, Map<String, Map<String, String>>> entry : res.entrySet()) {
                    out = new BufferedOutputStream(Files.newOutputStream(FileUtils.touchFile(dir, entry.getKey(), "json").toPath()));
                    out.write(JSON.toJSONBytes(entry.getValue(), SerializerFeature.PrettyFormat));
                    out.close();
                }
                out = new BufferedOutputStream(Files.newOutputStream(FileUtils.touchFile(dir, Constants.LANGUAGE_MAP_NAME, "json").toPath()));
                out.write(JSON.toJSONBytes(mLang, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteNullStringAsEmpty));
                out.close();
            }

            @Override
            public void invokeHeadMap(Map<Integer, String> t, AnalysisContext context) {
                // 处理表头
                for (int i = 1; i < t.size(); i++) {

                    if (StringUtils.isNotBlank(t.get(i))) {
                        String column;
                        String key = t.get(i);
                        // 使用标准名或生成的名
                        if (iso.containsKey(key) || iso.containsKey(key.toLowerCase())) {
                            column = iso.get(key);
                        } else {
                            column = String.format("lg_%d", i + 1);
                        }
                        isoIndex.put(i, column);
                        Map<String, String> tMap = new HashMap<>();
                        tMap.put("key", column);
                        tMap.put("value", t.get(i));
                        tMap.put("resource", String.format("%s/%s/%s.json", preURL, Constants.LANGUAGE_MAP_NAME, column));

                        mLang.add(tMap);
                        res.put(column, new HashMap<>());
                    }
                }
            }
        }).doReadSync();

        return mLang;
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