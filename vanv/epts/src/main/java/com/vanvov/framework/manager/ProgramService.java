package com.vanvov.framework.manager;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.quartz.service.ISysJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.File;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 系统服务
 * @date 2023/5/29
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ProgramService implements CommandLineRunner {
    private final VanvConfig config;
    private final ISysJobService sysJobService;
    private final MqttService mqttService;
    private final HomeService homeService;
    private final RedisCache redisCache;
    private final IEptStationService iEptStationService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = "threadExecutor")
    private ThreadPoolTaskExecutor threadExecutor;

    /**
     * 程序启动
     */
    @Override
    public void run(String... args) throws Exception {
        // 初始化定时任务
        sysJobService.init();
        // 初始化MQTT
        mqttService.init();
        // 分配基站序号
        homeService.belongNetwork();
        // 基站上报
        iEptStationService.initMqttResp();
        // 初始化文件目录
        VanvConfig.init();
        //TODO 初始化字体列表
        ImageUtils.initSysFonts();
        // 翻译文件不存在则初始化
        File file = new File(VanvConfig.getLanguagePath() + "/language.json");
        if (!file.isFile() || !file.exists()) {
            homeService.parseI18n(new ClassPathResource("NEW_LANGUAGE_FILE.xlsx").getInputStream());
        }

        String ipv4 = config.isOss() ? AddressUtils.getHostIPv4() : AddressUtils.getHostIp();
        // 启动参数
        log.info("IPV4:{} SSO:{} OSS:{} BMP_OSS:{} HTTP_PRE_URL:{}", ipv4, config.isSso() ? "Y" : "N", config.isOss() ? "Y" : "N", config.isBmp() ? "Y" : "N", VanvConfig.getHttpPreURL());
    }

    /**
     * 程序停止
     */
    @PreDestroy
    public void destroy() {
        // 清除组网
        redisCache.dropKeys(RedisKey.GROUP_STATION_BELONG + "*");
        // 清除名单发送标记
        redisCache.dropKeys(RedisKey.GROUP_STATION_WHITE_RECV + "*");
        // 清除已点名单
        redisCache.dropKeys(RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + "*");
        // 清除线程
        redisCache.dropKeys(RedisKey.GROUP_THREAD_ALIVE + "*");
        // 清除基站在线状态
        redisCache.dropKeys(RedisKey.GROUP_STATION_STATE + "*");
        shutdownAsyncManager();
    }

    /**
     * 停止异步执行任务
     */
    private void shutdownAsyncManager() {
        try {
            log.info("====关闭后台任务任务线程池====");
            threadPoolTaskExecutor.shutdown();
            threadExecutor.shutdown();
            AsyncManager.me().shutdown();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}