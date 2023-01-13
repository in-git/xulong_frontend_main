package com.vanvov.common.utils;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * yml配置读取工具
 *
 * @author ljs
 * @ 2020年7月27日 上午9:19:53
 */
public class YmlUtil {

    private static final Map<String, Object> ymlMap;

    private static String env = null;

    static {
        ymlMap = new ConcurrentHashMap<>();
        getApplicationYml();
    }

    @SuppressWarnings("unchecked")
    private static void getApplicationYml() {
        try {
            String env = getEnv();
            Yaml yaml = new Yaml();
            InputStream url = YmlUtil.class.getClassLoader().getResourceAsStream("application-" + env + ".yml");
            if (url != null) {
                Map<String, Object> map = yaml.loadAs(url, Map.class);
                switchToMap(null, map);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private static void switchToMap(String myKey, Map<String, Object> map) {
        Iterator<String> it = map.keySet().iterator();
        myKey = myKey == null ? "" : myKey;
        String tKey = myKey;
        while (it.hasNext()) {
            String key = it.next();
            myKey = tKey + key;
            Object value = map.get(key);
            if (value instanceof Map) {
                switchToMap(myKey.concat("."), (Map<String, Object>) value);
            } else {
                if (null != value) {
                    ymlMap.put(myKey, value);
                }
            }
        }
    }

    public static String getEnv() {
        if (env == null) {
            try {
                Yaml yaml = new Yaml();
                InputStream url = YmlUtil.class.getClassLoader().getResourceAsStream("application.yml");
                if (url != null) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = yaml.loadAs(url, Map.class);
                    switchToMap(null, map);
                    env = getStr("spring.profiles.active");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return env;
    }

    public static String getPrefix() {
        return getStr("vanv.name") + ":" + getEnv() + ":";
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        return (T) ymlMap.get(key);
    }

    public static String getStr(String key) {
        return String.valueOf(ymlMap.get(key));
    }

}
