package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.modules.common.utils.FileUtils;
import lombok.Getter;
import lombok.ToString;

import java.util.HashMap;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 资源路径
 * @date 2024/4/25
 */

@Getter
@ToString
public enum ResourcePaths implements IEnum<String> {
    IMAGE("0", "image"), VIDEO("1", "video"), FONT("2", "font"), DOCUMENT("3", "document"), TAR("4", "tar"), OTHER("5", "other");
    private final String value;
    private final String path;

    ResourcePaths(String value, String path) {
        this.value = value;
        this.path = path;
    }

    /**
     * 各类型文件存储路径
     */
    public static Map<String, String> paths(boolean oss) {
        String prefix = (oss ? AddressUtils.getHostIPv4() : "") + FileUtils.relativePath(VanvConfig.getCommonPath(), VanvConfig.getProfile()) + "/";
        Map<String, String> tPaths = new HashMap<>();
        for (ResourcePaths path : ResourcePaths.values()) {
            tPaths.put(path.value, prefix + path.path);
        }
        return tPaths;
    }
}
