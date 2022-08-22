package com.vanvov.framework.manager;

import com.vanvov.mqtt.client.MqttService;
import com.vanvov.quartz.service.ISysJobService;
import com.vanvov.system.service.ISysConfigService;
import com.vanvov.system.service.ISysDictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * @description: 启动初始化数据
 * @author: Mao
 * @create: 2021-06-07 17:29
 */
@Component
public class StartManager implements CommandLineRunner {

	@Autowired
	private ISysConfigService sysConfigService;

	@Autowired
	private ISysJobService sysJobService;

	@Autowired
	private ISysDictTypeService sysDictTypeService;

	@Autowired
	private MqttService mqttService;

	@Override
	public void run(String... args) throws Exception {
		sysConfigService.loadingConfigCache();
		sysDictTypeService.loadingDictCache();
		sysJobService.init();

		mqttService.init();
	}
}
