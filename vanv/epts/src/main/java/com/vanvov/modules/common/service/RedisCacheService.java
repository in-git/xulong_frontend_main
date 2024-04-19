package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/2/9
 */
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

    public boolean increment(String key, int step) {
        return increment(key, step, 1);
    }


    /**
     * 存在指定前缀缓存值
     *
     * @param pattern 字符串前缀
     */
    public boolean hasValues(final String pattern) {
        Set keys = redisTemplate.keys(pattern);
        return keys != null && !keys.isEmpty();
    }

    /**
     * KEY 重命名
     *
     * @param key  原始KEY
     * @param nKey 新KEy
     */
    public void rename(String key, String nKey) {
        redisTemplate.rename(key, nKey);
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
     * 批量写入
     *
     * @param object 键/值
     * @param expire 超时
     * @param unit   时间单位
     */
    public <T> void multiObjectCache(Map<String, T> object, int expire, TimeUnit unit) {
        redisTemplate.opsForValue().multiSet(object);
        if (expire > 0) {
            object.keySet().forEach(t -> redisTemplate.expire(t, expire, unit == null ? TimeUnit.SECONDS : unit));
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
     * @param object 键/值
     */
    public <T> void multiObjectCache(Map<String, T> object) {
        multiObjectCache(object, 0, null);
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
    public <T> void addHashSet(String key, T object, int expire, TimeUnit unit) {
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
    public <T> void addHashSet(String key, T object) {
        addHashSet(key, object, 0, null);
    }

    /**
     * @param key     键
     * @param hashKey 值
     */
    public boolean hashSetKey(String key, String hashKey) {
        Boolean aBoolean = redisTemplate.opsForSet().isMember(key, hashKey);
        return aBoolean != null && aBoolean;
    }

    /**
     * 读取Set值
     */
    public <T> Set<T> getSetAll(String key) {
        if (countHashSet(key) > 0) {
            return redisTemplate.opsForSet().members(key);
        }
        return new HashSet<>();
    }

    /**
     * 删除SET子项
     */
    public int delHashSet(String key, Object... hashKey) {
        if (hashKey == null) return 0;
        redisTemplate.opsForSet().remove(key, hashKey);
        return hashKey.length;
    }

    /**
     * @param key     索引键
     * @param hashKey hash键名
     * @param object  hash键值
     * @param expire  过期时间
     * @param unit    时间单位
     * @param <T>     值类型
     */

    public <T> void addHash(String key, String hashKey, T object, int expire, TimeUnit unit) {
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
    public <T> void addHash(String key, String hashKey, T object) {
        addHash(key, hashKey, object, 0, null);
    }


    /**
     * @param key     键
     * @param hashKey 值
     */
    public boolean hashKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    /**
     * @param key     索引键
     * @param hashKey hash键名
     * @param <T>     值类型
     */
    public <T> T getHash(String key, String hashKey) {
        return (T) redisTemplate.opsForHash().get(key, hashKey);
    }

    /**
     * @param key     索引键
     * @param hashKey hash键
     */
    public int deleteHash(String key, Object... hashKey) {
        if (hashKey == null) return 0;
        redisTemplate.opsForHash().delete(key, hashKey);
        return hashKey.length;
    }

    /**
     * 获取Map所有值
     */
    public <T> Map<String, T> getHashAll(String key) {
        if (countHash(key) > 0) {
            return redisTemplate.opsForHash().entries(key);
        }
        return new HashMap<>();
    }

    /**
     * 统计Set个数
     */
    public Long countHashSet(String key) {
        if (hashObject(key)) {
            Long size = redisTemplate.opsForSet().size(key);
            return size == null ? 0 : size;
        }
        return 0L;
    }

    /**
     * 统计Map个数
     */
    public Long countHash(String key) {
        if (hashObject(key)) {
            return redisTemplate.opsForHash().size(key);
        }
        return 0L;
    }

    /**
     * 统计List个数
     */
    public Long countList(String key) {
        if (hashObject(key)) {
            Long size = redisTemplate.opsForList().size(key);
            return size == null ? 0 : size;
        }
        return 0L;
    }

    /**
     * 统zSet个数
     */
    public Long countZSet(String key) {
        if (hashObject(key)) {
            Long size = redisTemplate.opsForZSet().size(key);
            return size == null ? 0L : size;
        }
        return 0L;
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
     * 列尾追加数据
     *
     * @param data 值
     */
    public <T> void rPush(String key, T data) {
        redisTemplate.opsForList().rightPush(key, data);
    }

    /**
     * 列首插入数据
     *
     * @param data 值
     */
    public <T> void lPush(String key, T data) {
        redisTemplate.opsForList().leftPush(key, data);
    }

    /**
     * @param data 值
     */
    public <T> void rPushAll(String key, T... data) {
        redisTemplate.opsForList().rightPushAll(key, data);
    }

    /**
     * 数据出列
     *
     * @param count 数量
     */
    public <T> List<T> lPop(String key, int count) {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return new ArrayList<>();
        }
        return redisTemplate.opsForList().leftPop(key, count);
    }

    /**
     * 获取所有List数据
     */
    public <T> List<T> popAll(String key) {
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            return new ArrayList<>();
        }
        return redisTemplate.opsForList().leftPop(key, countList(key));
    }
}