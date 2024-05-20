package com.vanvov.framework.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.sts20150401.Client;
import com.aliyun.teaopenapi.models.Config;
import com.vanvov.framework.config.properties.AliProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/24
 */

@Configuration
public class AliConfig {
    @Autowired
    private AliProperties properties;

    @Bean("aliSts")
    public Client client() throws Exception {
        String accessKeyId = properties.getId();
        String accessKeySecret = properties.getKey();
        String endpoint = properties.getStsEndpoint();
        Config config = new Config().setAccessKeyId(accessKeyId).setAccessKeySecret(accessKeySecret).setEndpoint(endpoint).setRegionId(endpoint.split("\\.")[1]);
        return new Client(config);
    }

    @Bean(name = "aliOss")
    public OSS oss() {
        // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
        //EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
        String accessKeyId = properties.getId();
        String accessKeySecret = properties.getKey();
        // 接入点
        String endpoint = properties.getOssEndpoint();
        // 使用代码嵌入的RAM用户的访问密钥配置访问凭证。
        CredentialsProvider credentialsProvider = new DefaultCredentialProvider(accessKeyId, accessKeySecret);
        // 创建OSSClient实例
        ClientBuilderConfiguration config = new ClientBuilderConfiguration();
        config.setConnectionTimeout(properties.getConnectTimeout());
        config.setRequestTimeout(properties.getReadTimeout());
        return new OSSClientBuilder().build("https://" + endpoint, credentialsProvider, config);
    }
}