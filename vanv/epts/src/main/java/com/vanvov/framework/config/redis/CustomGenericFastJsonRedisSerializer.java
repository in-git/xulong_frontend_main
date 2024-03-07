package com.vanvov.framework.config.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONB;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/3/12
 */
public class CustomGenericFastJsonRedisSerializer implements RedisSerializer<Object> {
    private final FastJsonConfig config;

    public CustomGenericFastJsonRedisSerializer() {
        this.config = new FastJsonConfig();
        this.config.setReaderFeatures(JSONReader.Feature.SupportAutoType);
        this.config.setWriterFeatures(JSONWriter.Feature.WriteClassName, JSONWriter.Feature.LargeObject);
    }

    public byte[] serialize(Object object) throws SerializationException {
        if (object == null) {
            return new byte[0];
        } else {
            try {
                return this.config.isJSONB() ? JSONB.toBytes(object, this.config.getWriterFeatures()) : JSON.toJSONBytes(object, this.config.getWriterFeatures());
            } catch (Exception var3) {
                throw new SerializationException("Could not serialize: " + var3.getMessage(), var3);
            }
        }
    }

    public Object deserialize(byte[] bytes) throws SerializationException {
        if (bytes != null && bytes.length != 0) {
            try {
                return this.config.isJSONB() ? JSONB.parseObject(bytes, Object.class, null, this.config.getReaderFilters(), this.config.getReaderFeatures()) : JSON.parseObject(bytes, Object.class, (String) null, this.config.getReaderFilters(), this.config.getReaderFeatures());
            } catch (Exception var3) {
                throw new SerializationException("Could not deserialize: " + var3.getMessage(), var3);
            }
        } else {
            return null;
        }
    }
}
