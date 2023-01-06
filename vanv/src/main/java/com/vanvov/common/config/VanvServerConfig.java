package com.vanvov.common.config;

import com.vanvov.common.constant.Constants;
import com.vanvov.common.utils.ip.IpUtils;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/1/5
 */

@NoArgsConstructor
@Component
public class VanvServerConfig {
    @Setter
    @Value("${server.port}")
    private int port;
    @Setter
    @Value("${server.servlet.context-path}")
    private String context;

    /**
     * 访问前缀
     */
    public String getHttpPreURL() {
        return Constants.HTTP + IpUtils.getHostIp() + ":" + port + context;
    }

    /**
     * 访问前缀
     */
    public String getHttpsPreURL() {
        return Constants.HTTPS + IpUtils.getHostIp() + ":" + port + context;

    }
}
