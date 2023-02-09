package com.vanvov.modules.v2.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/2/9
 */
@Slf4j

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@Component
public class RedisCacheService {
    public final RedisTemplate redisTemplate;

    /**
     * @param step 计数步数
     * @param init 初始值
     * @return true 首次添加
     */
    public boolean increment(String key, int step, int init) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.opsForValue().increment(key, step);
            return false;
        }
        redisTemplate.opsForValue().set(key, init);
        return true;
    }

    public boolean increment(String key) {
        return increment(key, 1, 1);
    }

    /**
     * @param expire 超时
     * @param unit   时间单位
     */
    public <T> void setExpireObjectCache(String key, T object, int expire, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, object);
        if (expire > 0) {
            redisTemplate.expire(key, expire, unit == null ? TimeUnit.SECONDS : unit);
        }
    }

    public <T> void setObjectCache(String key, T object) {
        setExpireObjectCache(key, object, 0, null);
    }

    /**
     * 获取对象
     */
    public <T> T getObjectCache(String key) {
        ValueOperations<String, T> value = redisTemplate.opsForValue();
        return value.get(key);
    }

    /**
     * 删除单个
     */
    public void deleteObject(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 删除多个
     */
    public long deleteObject(Collection<String> keys) {
        Long delete = redisTemplate.delete(keys);
        return delete == null ? 0 : delete;
    }

    /**
     * 判定键值是否存在
     */
    public boolean hasObjectKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
