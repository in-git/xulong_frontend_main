package com.vanvov.framework.manager;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.quartz.service.ISysJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * @description: 启动初始化数据
 * @author: Mao
 * @create: 2021-06-07 17:29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class StartManager implements CommandLineRunner {
    private final ISysJobService sysJobService;

    private final MqttService mqttService;

    private final HomeService homeService;

    @Override
    public void run(String... args) throws Exception {

        sysJobService.init();

        mqttService.init();

        VanvConfig.init();

        ImageUtils.initSysFonts();

        // 翻译文件不存在则初始化
        File file = new File(VanvConfig.getLanguagePath() + "/language.json");
        if (!file.isFile() || !file.exists()) {
            homeService.parseLanguage(new ClassPathResource("NEW_LANGUAGE_FILE.xlsx").getInputStream());
        }
    }
}
