package com.vanvov.framework.manager;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.quartz.service.ISysJobService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.io.File;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 系统服务
 * @date 2023/5/29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ProgramService implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger("sys-user");
    private final ISysJobService sysJobService;
    private final MqttService mqttService;
    private final HomeService homeService;

    /**
     * 程序启动
     */
    @Override
    public void run(String... args) throws Exception {
        // 初始化定时任务
        sysJobService.init();
        // 初始化MQTT
        mqttService.init();
        // 初始化文件目录
        VanvConfig.init();
        //TODO 初始化字体列表
        ImageUtils.initSysFonts();
        // 翻译文件不存在则初始化
        File file = new File(VanvConfig.getLanguagePath() + "/language.json");
        if (!file.isFile() || !file.exists()) {
            homeService.parseLanguage(new ClassPathResource("NEW_LANGUAGE_FILE.xlsx").getInputStream());
        }
    }

    /**
     * 程序停止
     */
    @PreDestroy
    public void destroy() {
        shutdownAsyncManager();
    }

    /**
     * 停止异步执行任务
     */
    private void shutdownAsyncManager() {
        try {
            logger.info("====关闭后台任务任务线程池====");
            AsyncManager.me().shutdown();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}