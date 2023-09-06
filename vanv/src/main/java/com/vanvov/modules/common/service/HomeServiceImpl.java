package com.vanvov.modules.common.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.domain.LanguageISO;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/14
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class HomeServiceImpl implements HomeService {
    private final TokenService tokenService;

    private final IEptSendQueueService sendQueueService;

    private final IEptPriceTagService tagService;

    private final IEptStationService stationService;

    private final RedisCache redisCache;

    private final LanguageISO languageISO;

    /**
     * 设置关联的门店
     */
    private <T, R> void settingDept(List<Long> deptList, LambdaQueryWrapper<T> wrapper, SFunction<T, R> column) {
        if (deptList.size() == 0) return;
        if (deptList.size() == 1) {
            wrapper.eq(column, deptList.get(0));
        } else {
            wrapper.in(column, deptList);
        }
    }

    /**
     * 首页统计
     */
    @Override
    public Map<String, Object> homeState(String type) {
        // 当前用户
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

        List<Long> deptList = new ArrayList<>();
        if (!sysUser.isAdmin()) {
            /*if (sysUser.getRoles().stream().anyMatch(t -> "major".equals(t.getRoleKey()))) {
                deptList = storeService.lambdaQuery().select(EptStore::getId).eq(EptStore::getParentId, sysUser.getDeptId()).list().stream().map(EptStore::getId).collect(Collectors.toList());
            }*/
            deptList.add(sysUser.getDeptId());
            //deptList = deptList.stream().distinct().collect(Collectors.toList());
        }

        Map<String, Object> map = new HashMap<>();
        LocalDateTime tTime = null;
        if ("1".equals(type)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(System.currentTimeMillis());
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            tTime = LocalDateTime.ofInstant(calendar.toInstant(), ZoneId.systemDefault());
        } else if ("2".equals(type)) {
            tTime = LocalDateTime.now().minusHours(24);
        }
        // 下发队列
        LambdaQueryWrapper<EptSendQueue> sendWrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getStatus, EptSendQueue::getSendTime).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.UPDATING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATED).or().eq(EptSendQueue::getStatus, QueueStatus.OVERDUE)).ge(tTime != null, EptSendQueue::getSendTime, tTime);
        settingDept(deptList, sendWrapper, EptSendQueue::getDeptId);
        // 所有状态
        List<EptSendQueue> queues = sendQueueService.list(sendWrapper);
        Map<QueueStatus, List<EptSendQueue>> mQueue = queues.stream().collect(Collectors.groupingBy(EptSendQueue::getStatus));
        Map<String, Integer> mQueueValue = new HashMap<>();
        // 待更新
        mQueueValue.put("updating", Optional.ofNullable(mQueue.get(QueueStatus.UPDATING)).map(List::size).orElse(0));
        // 已完成
        mQueueValue.put("updated", Optional.ofNullable(mQueue.get(QueueStatus.UPDATED)).map(List::size).orElse(0));
        // 已超时
        mQueueValue.put("timeout", Optional.ofNullable(mQueue.get(QueueStatus.OVERDUE)).map(List::size).orElse(0));
        map.put("queue", mQueueValue);

        // 价签状态
        LambdaQueryWrapper<EptPriceTag> tagWrapper = new LambdaQueryWrapper<EptPriceTag>().select(EptPriceTag::getStatus);
        settingDept(deptList, tagWrapper, EptPriceTag::getDeptId);
        Map<String, List<EptPriceTag>> mTag = tagService.list(tagWrapper).stream().collect(Collectors.groupingBy(EptPriceTag::getStatus));
        Map<String, Integer> mTagValue = new HashMap<>();
        // 在线
        mTagValue.put("online", Optional.ofNullable(mTag.get(OnlineStatus.ON_LINE.getValue())).map(List::size).orElse(0));
        // 离线
        mTagValue.put("offline", Optional.ofNullable(mTag.get(OnlineStatus.OFF_LINE.getValue())).map(List::size).orElse(0));
        map.put("tag", mTagValue);

        // 基站状态
        LambdaQueryWrapper<EptStation> stWrapper = new LambdaQueryWrapper<EptStation>().select(EptStation::getStatus);
        settingDept(deptList, stWrapper, EptStation::getDeptId);
        Map<String, List<EptStation>> mStation = stationService.list(stWrapper).stream().collect(Collectors.groupingBy(EptStation::getStatus));
        Map<String, Integer> mStationValue = new HashMap<>();
        // 在线
        mStationValue.put("online", Optional.ofNullable(mStation.get(OnlineStatus.ON_LINE.getValue())).map(List::size).orElse(0));
        // 离线
        mStationValue.put("offline", Optional.ofNullable(mStation.get(OnlineStatus.OFF_LINE.getValue())).map(List::size).orElse(0));
        map.put("station", mStationValue);

        Long id = sysUser.getUserId();
        // 变频
        Map<String, String> mHz = new LinkedHashMap<>();
        LocalDate time = LocalDate.now();
        DateTimeFormatter pattern = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 0; i < 7; i++) {
            String format = pattern.format(time.minusDays(6 - i));
            String key = RedisKey.PRICE_TAG_CHANGE + id + format;
            String val = null;
            if (i < 6) {
                val = redisCache.getCacheObject(key);
            }
            if (val == null) {
                LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getQueueId).eq(EptSendQueue::getStatus, QueueStatus.UPDATED).between(EptSendQueue::getDoneTime, format + " 00:00:00", format + " 23:59:59");
                settingDept(deptList, wrapper, EptSendQueue::getDeptId);
                List<EptSendQueue> list = sendQueueService.list(wrapper);
                if (list == null || list.size() == 0) {
                    val = "0";
                } else {
                    val = String.valueOf(list.size());
                }
                if (i < 6) {
                    redisCache.setCacheObject(key, val, 8, TimeUnit.DAYS);
                }
            }
            mHz.put(format, val);
        }
        map.put("hz", mHz);
        return map;
    }

    /**
     * @param in 文件
     */
    @SneakyThrows
    @Override
    public boolean parseI18n(InputStream in) {
        if (in == null) return false;
        // 标准映射名
        Map<String, String> iso = languageISO.getISOList();
        // 标记存储标准名的index
        Map<Integer, String> isoIndex = new HashMap<>();
        // 存储结果
        Map<String, Map<String, Map<String, String>>> res = new HashMap<>();
        // 语言映射
        List<Map<String, String>> mLang = new ArrayList<>();
        // 字节数据
        byte[] bytes = in.readAllBytes();

        String preURL = VanvConfig.getHttpPre();
        log.info("mLang: {}", mLang);

        EasyExcel.read(new ByteArrayInputStream(bytes)).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invoke(Map<Integer, String> t, AnalysisContext context) {

            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext analysisContext) {

            }

            @Override
            public void invokeHeadMap(Map<Integer, String> t, AnalysisContext context) {
                for (Map.Entry<Integer, String> entry : t.entrySet()) {
                    if (null == entry.getValue()) return;

                }
            }
        }).doReadAll();

        return true;
    }

    /**
     * @param in 文件
     */
    @SneakyThrows
    @Override
    public List<Map<String, String>> parseLanguage(InputStream in) {
        if (in == null) return null;
        // 标准映射名
        Map<String, String> iso = languageISO.getISOList();
        // 标记存储标准名的index
        Map<Integer, String> isoIndex = new HashMap<>();
        // 存储结果
        Map<String, Map<String, Map<String, String>>> res = new HashMap<>();
        // 语言映射
        List<Map<String, String>> mLang = new ArrayList<>();
        // 字节数据
        byte[] bytes = in.readAllBytes();

        String preURL = VanvConfig.getHttpPre();
        EasyExcel.read(new ByteArrayInputStream(bytes)).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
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
                // 语言文件版本
                Map<String, Object> obj = new HashMap<>();
                obj.put("version", System.currentTimeMillis());
                obj.put("data", mLang);

                out.write(JSON.toJSONBytes(obj, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteNullStringAsEmpty));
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
        // 存储翻译文件
        FileUtils.writeFile(VanvConfig.getDownloadPath(), "NEW_LANGUAGE_FILE", "xlsx", bytes);
        return mLang;
    }
}