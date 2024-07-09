package com.vanvov.common.config;

import cn.hutool.core.io.FileUtil;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.enums.ResourcePaths;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 读取项目相关配置
 *
 * @author vanv
 */

@Data
@NoArgsConstructor
@Accessors(chain = true)
@Component
@ConfigurationProperties(prefix = "vanv")
public class VanvConfig {
    /**
     * 项目名称
     */
    private String name;

    /**
     * 版本
     */
    private String version;

    /**
     * 版权年份
     */
    private String copyrightYear;

    /**
     * 单点登录状态
     */
    private boolean sso;

    /**
     * 云存储状态
     */
    private boolean oss;

    /**
     * 从云端读取bmp
     */
    private boolean bmp;

    /**
     * 无需认证
     */
    private boolean security;

    /**
     * 上传路径
     */
    @Getter
    private static String profile;
    /**
     * 获取地址开关
     */
    @Getter
    private static boolean addressEnabled;


    private static volatile String ipv4;

    public void setProfile(String profile) {
        VanvConfig.profile = profile;
    }

    public void setAddressEnabled(boolean addressEnabled) {
        VanvConfig.addressEnabled = addressEnabled;
    }

    /**
     * 初始化目录
     */
    public static void init() {

        FileUtil.mkdir(getProfile());

        FileUtil.mkdir(getAvatarPath());

        FileUtil.mkdir(getUploadPath());

        FileUtil.mkdir(getDownloadPath());

        FileUtil.mkdir(getUpgradePath());

        FileUtil.mkdir(getLanguagePath());

        FileUtil.mkdir(getTempPath());

        FileUtil.mkdir(getTemplateImagePath());

        FileUtil.mkdir(getTemplateTagPath());

        FileUtil.mkdir(getCommonPath());

        FileUtil.mkdir(getFonts());

        for (ResourcePaths value : ResourcePaths.values()) {
            FileUtil.mkdir(getCommonPath() + "/" + value.getPath());
        }
    }

    /**
     * 单点登录
     */
    public boolean isSso() {
        String property = System.getProperty("sso");
        return property == null ? sso : "Y".equals(property);
    }

    /**
     * 云存储
     */
    public boolean isOss() {
        String property = System.getProperty("oss");
        return property == null ? oss : "Y".equals(property);
    }

    /**
     * bmp本地存储
     */
    public boolean isBmp() {
        String property = System.getProperty("bmp");
        return property == null ? bmp : "Y".equals(property);
    }

    /**
     * 无登录
     */
    public boolean isSecurity() {
        String property = System.getProperty("security");
        return property == null ? security : "Y".equals(property);
    }

    /**
     * 访问IP协议前缀
     */
    public static synchronized String getHttpPreURL() {
        if (ipv4 == null) {
            // 协议
            boolean SSL = "Y".equals(System.getProperty("SSL"));
            String proto = SSL ? "https://" : "http://";
            // 代理端口,默认443/80端口
            String port = System.getProperty("port", SSL ? "443" : "80");
            // 内网运行
            if (!"Y".equals(System.getProperty("cloud"))) {
                Environment environment = SpringUtils.getBean(Environment.class);
                // 不使用nginx代理
                if (!"Y".equals(System.getProperty("nginx"))) {
                    port = environment.getProperty("local.server.port");
                }
                String context = environment.getProperty("server.servlet.context-path");
                ipv4 = proto + AddressUtils.getHostIp() + ":" + port + context;
            } else {// 云主机
                String domain = System.getProperty("domain", null);
                if (domain == null) {
                    ipv4 = proto + AddressUtils.getHostIPv4() + ":" + port;
                } else {
                    ipv4 = proto + domain + ":" + port;
                }
            }
        }
        return ipv4;
    }

    /**
     * 访问路径前缀
     */
    public static String getHttpPre() {
        return getHttpPreURL() + Constants.RESOURCE_PREFIX;
    }

    /**
     * 头像上传路径
     */
    public static String getAvatarPath() {
        return getProfile() + "/avatar";
    }

    /**
     * 下载路径
     */
    public static String getDownloadPath() {
        return getProfile() + "/download";
    }

    /**
     * 获取上传路径
     */
    public static String getUploadPath() {
        return getProfile() + "/upload";
    }

    /**
     * 基站升级包路径
     */
    public static String getUpgradePath() {
        return getProfile() + "/upgrade";
    }

    /**
     * 语言包路径
     */
    public static String getLanguagePath() {
        return getProfile() + "/language";
    }

    /**
     * 临时目录
     */
    public static String getTempPath() {
        return getProfile() + "/temp";
    }

    /**
     * 模板预览
     */
    public static String getTemplateImagePath() {
        return getUploadPath() + "/template";
    }

    /**
     * 价签预览
     */
    public static String getTemplateTagPath() {
        return getUploadPath() + "/tag";
    }

    /**
     * 通用上传
     */
    public static String getCommonPath() {
        return getUploadPath() + "/common";
    }

    /**
     * 字体目录
     */
    public static String getFonts() {
        return getUploadPath() + "/fonts";
    }
}