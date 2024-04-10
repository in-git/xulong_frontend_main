package com.vanvov.modules.common.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSSException;
import com.aliyun.sts20150401.Client;
import com.aliyun.sts20150401.models.AssumeRoleRequest;
import com.aliyun.sts20150401.models.AssumeRoleResponse;
import com.aliyun.sts20150401.models.AssumeRoleResponseBody;
import com.aliyun.teautil.models.RuntimeOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.domain.LanguageISO;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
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

    private final IEptStoreService iEptStoreService;

    private final IEptSendQueueService sendQueueService;

    private final IEptPriceTagService tagService;

    private final IEptStationService stationService;

    private final RedisCache redisCache;

    private final LanguageISO languageISO;

    private final VanvConfig config;

    private final AliProperties aliProperties;


    /**
     * 首页统计
     */
    @Override
    public Map<String, Object> homeState(String type) {
        // 当前用户
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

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
        LambdaQueryWrapper<EptSendQueue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptSendQueue::getStatus, EptSendQueue::getSendTime).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.UPDATING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATED).or().eq(EptSendQueue::getStatus, QueueStatus.TIMEOUT)).eq(!sysUser.isAdmin(), EptSendQueue::getDeptId, sysUser.getDeptId()).ge(tTime != null, EptSendQueue::getSendTime, tTime);

        // 所有状态
        List<EptSendQueue> queues = sendQueueService.list(queryWrapper);
        Map<QueueStatus, List<EptSendQueue>> mQueue = queues.stream().collect(Collectors.groupingBy(EptSendQueue::getStatus));
        Map<String, Integer> mQueueValue = new HashMap<>();
        // 待更新
        mQueueValue.put("updating", Optional.ofNullable(mQueue.get(QueueStatus.UPDATING)).map(List::size).orElse(0));
        // 已完成
        mQueueValue.put("updated", Optional.ofNullable(mQueue.get(QueueStatus.UPDATED)).map(List::size).orElse(0));
        // 已超时
        mQueueValue.put("timeout", Optional.ofNullable(mQueue.get(QueueStatus.TIMEOUT)).map(List::size).orElse(0));
        map.put("queue", mQueueValue);

        // 价签状态
        LambdaQueryWrapper<EptPriceTag> tagWrapper = new LambdaQueryWrapper<>();
        tagWrapper.select(EptPriceTag::getStatus).eq(!sysUser.isAdmin(), EptPriceTag::getDeptId, sysUser.getDeptId());
        Map<String, List<EptPriceTag>> mTag = tagService.list(tagWrapper).stream().collect(Collectors.groupingBy(EptPriceTag::getStatus));
        Map<String, Integer> mTagValue = new HashMap<>();
        // 在线
        mTagValue.put("online", Optional.ofNullable(mTag.get(OnlineStatus.ON_LINE.getValue())).map(List::size).orElse(0));
        // 离线
        mTagValue.put("offline", Optional.ofNullable(mTag.get(OnlineStatus.OFF_LINE.getValue())).map(List::size).orElse(0));
        map.put("tag", mTagValue);

        // 基站状态
        LambdaQueryWrapper<EptStation> stWrapper = new LambdaQueryWrapper<>();
        stWrapper.select(EptStation::getStatus).eq(!sysUser.isAdmin(), EptStation::getDeptId, sysUser.getDeptId());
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
            String key = RedisKey.JSON_REF_PRICE_TAG_DAILY_SIGNAL + id + format;
            String val = null;
            if (i < 6) {
                val = redisCache.getCacheObject(key);
            }
            if (val == null) {
                LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<>();
                wrapper.select(EptSendQueue::getQueueId).eq(!sysUser.isAdmin(), EptSendQueue::getDeptId, sysUser.getDeptId()).eq(EptSendQueue::getStatus, QueueStatus.UPDATED).between(EptSendQueue::getDoneTime, format + " 00:00:00", format + " 23:59:59");
                List<EptSendQueue> list = sendQueueService.list(wrapper);
                if (list == null || list.isEmpty()) {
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

    @Override
    public Map<String, String> ossToken() throws Exception {
        if (!config.isOss()) {
            throw new CustomTipsException("Not use oss service!");
        }

        Client aliSts = SpringUtils.getBean("aliSts");
        AssumeRoleRequest assumeRoleRequest = new AssumeRoleRequest();
        assumeRoleRequest.setRoleArn("acs:ram::1982758195387303:role/oss").setRoleSessionName("sts_browser@9527").setPolicy("{\"Statement\": [{\"Action\": [\"*\"],\"Effect\": \"Allow\",\"Resource\": [\"acs:oss:*:*:*\"]}],\"Version\":\"1\"}");
        RuntimeOptions runtimeOptions = new RuntimeOptions();

        try {
            String endpoint = aliProperties.getOssEndpoint();
            AssumeRoleResponse role = aliSts.assumeRoleWithOptions(assumeRoleRequest, runtimeOptions);
            AssumeRoleResponseBody.AssumeRoleResponseBodyCredentials credentials = role.getBody().getCredentials();
            Map<String, String> object = new HashMap<>();
            object.put("region", endpoint.split("\\.")[0]);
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

    /**
     * @param in 文件
     */
    @SneakyThrows
    @Override
    public boolean parseI18n(InputStream in) {
        if (in == null) return false;
        // 标准映射名
        final Map<String, String> iso = languageISO.getISOList();
        // 标记存储标准名的index
        Map<Integer, String> i18n = new HashMap<>();
        // 存储结果
        Map<String, Map<String, Map<String, String>>> res = new HashMap<>();
        // 语言映射
        List<Map<String, String>> mLang = new ArrayList<>();
        // 字节数据
        byte[] bytes = in.readAllBytes();
        // 备份翻译文件
        File file = new File(VanvConfig.getDownloadPath() + "/NEW_LANGUAGE_FILE.xlsx");
        if (file.exists() && file.isFile()) {
            org.apache.commons.io.FileUtils.copyFile(file, new File(VanvConfig.getDownloadPath() + "/BACKUP_LANGUAGE_FILE.xlsx"));
        }
        // 存储翻译文件
        FileUtils.writeFile(VanvConfig.getDownloadPath(), "NEW_LANGUAGE_FILE", "xlsx", bytes);
        String preURL = VanvConfig.getHttpPre();
        EasyExcel.read(new ByteArrayInputStream(bytes)).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invoke(Map<Integer, String> t, AnalysisContext context) {
                String sheetName = context.readSheetHolder().getSheetName();
                if (sheetName.contains("|")) {
                    sheetName = sheetName.split("\\|")[1];
                }
                for (Map.Entry<Integer, String> entry : i18n.entrySet()) {
                    Map<String, Map<String, String>> module;
                    if (!res.containsKey(entry.getValue())) {
                        module = new HashMap<>();
                    } else {
                        module = res.get(entry.getValue());
                    }

                    Map<String, String> kv = module.containsKey(sheetName) ? module.get(sheetName) : new HashMap<>();
                    int i = entry.getKey();
                    for (Map.Entry<Integer, String> tEntry : t.entrySet()) {
                        if (null == tEntry.getValue() || tEntry.getValue().isEmpty()) break;
                        kv.put(t.get(0), t.get(i));
                    }
                    module.put(sheetName, kv);
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {

            }

            @Override
            public void invokeHeadMap(Map<Integer, String> t, AnalysisContext context) {
                if (!i18n.isEmpty()) return;

                int index = 0;
                for (Map.Entry<Integer, String> entry : t.entrySet()) {
                    if (null == entry.getValue() || entry.getValue().isEmpty()) return;
                    String lang = "lg_" + index;
                    String value = entry.getValue();
                    if (iso.containsKey(entry.getValue())) {
                        lang = iso.get(entry.getValue());
                    }
                    i18n.put(index, lang);
                    // 每种语言一个模块集合
                    res.put(lang, new HashMap<>());

                    Map<String, String> tMap = new HashMap<>();
                    tMap.put("key", lang);
                    tMap.put("value", value);
                    tMap.put("resource", String.format("%s/%s/%s.json", preURL, Constants.LANGUAGE_MAP_NAME, lang));

                    mLang.add(tMap);

                    index++;
                }
            }
        }).doReadAll();

        String dir = VanvConfig.getLanguagePath();
        BufferedOutputStream out;
        for (Map.Entry<String, Map<String, Map<String, String>>> entry : res.entrySet()) {
            out = new BufferedOutputStream(Files.newOutputStream(FileUtils.touchFile(dir, entry.getKey(), "json").toPath()));
            out.write(JSON.toJSONBytes(entry.getValue(), JSONWriter.Feature.PrettyFormat));
            out.close();
        }
        out = new BufferedOutputStream(Files.newOutputStream(FileUtils.touchFile(dir, Constants.LANGUAGE_MAP_NAME, "json").toPath()));
        // 语言文件版本
        Map<String, Object> obj = new HashMap<>();
        obj.put("version", System.currentTimeMillis());
        obj.put("data", mLang);

        out.write(JSON.toJSONBytes(obj, JSONWriter.Feature.WriteMapNullValue, JSONWriter.Feature.WriteNullStringAsEmpty));
        out.close();
        return true;
    }

    @Override
    public void belongNetwork() {
        LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStore::getId, EptStore::getStoreName, EptStore::getStoreNo)/*.eq(EptStore::getStatus, "0")*/;
        for (EptStore t : iEptStoreService.list(wrapper)) {
            log.info("Station network distribution: {} => {}", t.getStoreName(), t.getStoreNo());
            stationService.belongNetwork(t.getId());
            stationService.belongNetworkCache(t.getId());
        }
    }
}