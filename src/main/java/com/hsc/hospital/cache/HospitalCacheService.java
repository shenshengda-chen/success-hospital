package com.hsc.hospital.cache;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class HospitalCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    public <T> T get(String key, Class<T> type) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return JSON.parseObject(String.valueOf(value), type);
    }

    public <T> List<T> getList(String key, Class<T> elementType) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return JSONArray.parseArray(String.valueOf(value), elementType);
    }

    public <T> void set(String key, T value, long ttlSeconds) {
        if (value == null) {
            return;
        }
        redisTemplate.opsForValue().set(key, JSON.toJSONString(value), ttlSeconds, TimeUnit.SECONDS);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void delete(Collection<String> keys) {
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public <T> T getOrLoad(String key, Class<T> type, Supplier<T> loader, long ttlSeconds) {
        try {
            T cached = get(key, type);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis get failed, fallback to DB. key={}", key, e);
            return loader.get();
        }
        T loaded = loader.get();
        if (loaded != null) {
            try {
                set(key, loaded, ttlSeconds);
            } catch (Exception e) {
                log.warn("Redis set failed. key={}", key, e);
            }
        }
        return loaded;
    }

    public <T> List<T> getOrLoadList(String key, Class<T> elementType, Supplier<List<T>> loader, long ttlSeconds) {
        try {
            List<T> cached = getList(key, elementType);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis get list failed, fallback to DB. key={}", key, e);
            return loader.get();
        }
        List<T> loaded = loader.get();
        if (loaded != null) {
            try {
                set(key, loaded, ttlSeconds);
            } catch (Exception e) {
                log.warn("Redis set list failed. key={}", key, e);
            }
        }
        return loaded;
    }
}
