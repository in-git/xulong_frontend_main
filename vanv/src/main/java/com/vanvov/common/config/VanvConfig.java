package com.vanvov.common.config;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.boot.context.properties.ConfigurationProperties;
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
     * 实例演示开关
     */
    private boolean demoEnabled;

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

    public void setProfile(String profile) {
        VanvConfig.profile = profile;
    }

    public void setAddressEnabled(boolean addressEnabled) {
        VanvConfig.addressEnabled = addressEnabled;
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

}
