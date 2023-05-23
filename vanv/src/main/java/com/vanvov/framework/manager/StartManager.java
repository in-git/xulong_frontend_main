package com.vanvov.framework.manager;

import cn.hutool.core.io.FileUtil;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.service.HomeService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.quartz.service.ISysJobService;
import com.vanvov.system.service.ISysConfigService;
import com.vanvov.system.service.ISysDictTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Locale;

/**
 * @description: 启动初始化数据
 * @author: Mao
 * @create: 2021-06-07 17:29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class StartManager implements CommandLineRunner {
    public static Locale LOCALE;

    private final ISysConfigService sysConfigService;

    private final ISysJobService sysJobService;

    private final ISysDictTypeService sysDictTypeService;

    private final MqttService mqttService;

    private final HomeService homeService;

    @Override
    public void run(String... args) throws Exception {

        sysConfigService.loadingConfigCache();

        sysDictTypeService.loadingDictCache();

        sysJobService.init();

        mqttService.init();

        // 设置默认语言
        LOCALE = "true".equals(System.getProperty("zh", "false")) ? Locale.CHINA : Locale.US;

        // 初始化系统字体列表
        ImageUtils.initSysFonts();

        // 初始化文件目录

        FileUtil.mkdir(VanvConfig.getProfile());

        FileUtil.mkdir(VanvConfig.getAvatarPath());

        FileUtil.mkdir(VanvConfig.getUploadPath());

        FileUtil.mkdir(VanvConfig.getDownloadPath());

        FileUtil.mkdir(VanvConfig.getUpgradePath());

        FileUtil.mkdir(VanvConfig.getLanguagePath());

        FileUtil.mkdir(VanvConfig.getTemplateImagePath());

        FileUtil.mkdir(VanvConfig.getTemplateTagPath());

        FileUtil.mkdir(VanvConfig.getCommonPath());
        // 判断文件是否存在，不错在则初始化
        File file = new File(VanvConfig.getLanguagePath() + "/language.json");
        if (!file.isFile() || !file.exists()) {
            // 初始化语言
            Resource resource = new ClassPathResource("NEW_LANGUAGE_FILE.xlsx");
            homeService.parseLanguage(resource.getInputStream());
        }
    }

}
