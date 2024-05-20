package com.vanvov.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/24
 */
@Data
@Component
@ConfigurationProperties(prefix = "ali")
public class AliProperties {
    /**
     * ID
     */
    private String id;
    /**
     * KEY
     */
    private String key;
    /**
     * STS接入点
     */
    private String stsEndpoint;
    /**
     * OSS接入点
     */
    private String ossEndpoint;
    /**
     * bucket
     */
    private String bucket;
    /**
     * 连接超时
     */
    private Integer connectTimeout;
    /**
     * 读取超时
     */
    private Integer readTimeout;
}
