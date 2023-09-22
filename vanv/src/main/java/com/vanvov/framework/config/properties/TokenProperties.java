package com.vanvov.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "token")
public class TokenProperties {
    /**
     * 令牌标识
     */
    private String header;
    /**
     * 令牌秘钥
     */
    private String secret;
    /**
     * 令牌有效期（默认120分钟）
     */
    private int expireTime;
    /**
     * 前缀
     */
    private String prefix;
}
