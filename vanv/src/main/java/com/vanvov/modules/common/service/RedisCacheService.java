package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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

    public boolean increment(String key, int step) {
        return increment(key, step, 1);
    }

    /**
     * @param key    键
     * @param object 值
     * @param expire 超时
     * @param unit   时间单位
     */
    public <T> void setObjectCache(String key, T object, int expire, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, object);
        if (expire > 0) {
            redisTemplate.expire(key, expire, unit == null ? TimeUnit.SECONDS : unit);
        }
    }

    /**
     * @param key    键
     * @param object 值
     */
    public <T> void setObjectCache(String key, T object) {
        setObjectCache(key, object, 0, null);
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
    public Long deleteObject(Collection<String> keys) {
        Long delete = redisTemplate.delete(keys);
        return delete == null ? 0L : delete;
    }

    /**
     * @param key 键名
     */
    public boolean hashObject(String key) {
        Boolean aBoolean = redisTemplate.hasKey(key);
        return aBoolean != null && aBoolean;
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit) {
        Boolean expire = redisTemplate.expire(key, timeout, unit);
        return expire != null && expire;
    }

    /**
     * @param key    键名
     * @param object 初始值
     * @param expire 过期时间
     * @param unit   时间单位
     * @param <T>    值类型
     */
    public <T> void setHashSet(String key, T object, int expire, TimeUnit unit) {
        redisTemplate.opsForSet().add(key, object);
        if (expire > 0) {
            redisTemplate.expire(key, expire, unit == null ? TimeUnit.SECONDS : unit);
        }
    }

    /**
     * @param key    键名
     * @param object 初始值
     * @param <T>    值类型
     */
    public <T> void setHashSet(String key, T object) {
        setHashSet(key, object, 0, null);
    }

    /**
     * @param key     键
     * @param hashKey 值
     */
    public boolean hashHashSetKey(String key, String hashKey) {
        Boolean aBoolean = redisTemplate.opsForSet().isMember(key, hashKey);
        return aBoolean != null && aBoolean;
    }

    /**
     * @param key     键名
     * @param hashKey 值
     */
    public void removeHashSet(String key, String hashKey) {
        redisTemplate.opsForSet().remove(key, hashKey);
    }

    /**
     * 统计Set个数
     *
     * @param key 键
     */
    public Long zCount(String key) {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return 0L;
        }
        Long size = redisTemplate.opsForSet().size(key);
        return size == null ? 0 : size;
    }

    /**
     * @param key     索引键
     * @param hashKey hash键名
     * @param object  hash键值
     * @param expire  过期时间
     * @param unit    时间单位
     * @param <T>     值类型
     */

    public <T> void setHashMap(String key, String hashKey, T object, int expire, TimeUnit unit) {
        redisTemplate.opsForHash().put(key, hashKey, object);
        if (expire > 0) {
            redisTemplate.expire(key, expire, unit == null ? TimeUnit.SECONDS : unit);
        }
    }

    /**
     * @param key     索引键
     * @param hashKey hash键名
     * @param object  hash键值
     * @param <T>     值类型
     */
    public <T> void setHashMap(String key, String hashKey, T object) {
        setHashMap(key, hashKey, object, 0, null);
    }

    /**
     * @param key     索引键
     * @param hashKey hash键
     */
    public int removeHashMap(String key, Object... hashKey) {
        if (hashKey == null) return 0;
        redisTemplate.opsForHash().delete(key, hashKey);
        return hashKey.length;
    }

    /**
     * @param key     索引键
     * @param hashKey hash键名
     * @param <T>     值类型
     */
    public <T> T getHashMap(String key, String hashKey) {
        return (T) redisTemplate.opsForHash().get(key, hashKey);
    }

    /**
     * @param subscriber 订阅频道
     * @param data       数据
     */
    public <T> void publish(String subscriber, String channel, T data) {
        JSONObject object = new JSONObject();
        object.put("subscriber", subscriber);
        object.put("topic", data);
        redisTemplate.convertAndSend(channel, object);
    }

    /**
     * 消息入列
     *
     * @param key  键
     * @param data 值
     */
    public <T> void rPush(String key, T data) {
        redisTemplate.opsForList().rightPush(key, data);
    }

    /**
     * @param key
     * @param data
     * @param <T>
     */
    public <T> void rPushAll(String key, T... data) {
        redisTemplate.opsForList().rightPushAll(key, data);
    }

    /**
     * 去除指定数量数据
     *
     * @param key   键
     * @param count 数量
     */
    public <T> List<T> lPop(String key, int count) {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return new ArrayList<>();
        }
        return redisTemplate.opsForList().leftPop(key, count);
    }

    /**
     * 统计List个数
     *
     * @param key 键
     */
    public Long count(String key) {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return 0L;
        }
        Long size = redisTemplate.opsForList().size(key);
        return size == null ? 0 : size;
    }
}