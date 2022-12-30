package com.vanvov.modules.v2.common.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 系统接口
 * @date 2022/12/16
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/v2/sys/api")
public class EptSysController {
    private final static String FORMAT = ".json";

    private final ServerConfig config;

    public final LanguageISO languageISO;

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
                //#https://zhuanlan.zhihu.com/p/94703855
                BufferedOutputStream out;
                for (Map.Entry<String, Map<String, Map<String, String>>> entry : res.entrySet()) {
                    out = new BufferedOutputStream(new FileOutputStream(String.format("%s/%s%s", dir, entry.getKey(), FORMAT)));
                    out.write(JSON.toJSONBytes(entry.getValue(), SerializerFeature.PrettyFormat));
                    out.close();
                }

                out = new BufferedOutputStream(new FileOutputStream(dir + "/" + Constants.LANGUAGE_MAP_NAME + FORMAT));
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
                        if (iso.containsKey(key)) {
                            column = iso.get(key);
                        } else {
                            column = String.format("lg_%d", i + 1);
                        }
                        isoIndex.put(i, column);
                        Map<String, String> tMap = new HashMap<>();
                        tMap.put("key", column);
                        tMap.put("value", t.get(i));
                        tMap.put("resource", config.getUrlInIP() + Constants.RESOURCE_PREFIX + "/" + Constants.LANGUAGE_MAP_NAME + "/" + column + FORMAT);

                        mLang.add(tMap);
                        res.put(column, new HashMap<>());
                    }

                }
            }
        }).doReadSync();

        return mLang;
    }

}
