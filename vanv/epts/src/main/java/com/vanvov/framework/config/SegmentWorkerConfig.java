package com.vanvov.framework.config;

import me.yingrui.segment.core.SegmentWorker;
import me.yingrui.segment.core.SegmentWorkerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/4/18
 */

@Configuration
public class SegmentWorkerConfig {
    @Bean("segmentWorker")
    public SegmentWorker segmentWorker() {
        Map<String, String> params = new HashMap<>();
        params.put("minimize.word", "true");
        return SegmentWorkerBuilder.build(params);
    }
}
