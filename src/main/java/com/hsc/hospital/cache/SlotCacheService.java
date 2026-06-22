package com.hsc.hospital.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlotCacheService {

    private final StringRedisTemplate stringRedisTemplate;

    private DefaultRedisScript<Long> slotDecrScript;

    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("lua/slot_decr.lua");
            String script = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            slotDecrScript = new DefaultRedisScript<>();
            slotDecrScript.setScriptText(script);
            slotDecrScript.setResultType(Long.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load slot_decr.lua", e);
        }
    }

    public void initSlot(String arId, int remaining) {
        try {
            stringRedisTemplate.opsForValue().set(CacheKeyConstants.slot(arId), String.valueOf(remaining));
        } catch (Exception e) {
            log.warn("Redis initSlot failed. arId={}", arId, e);
        }
    }

    /**
     * @return 1=扣减成功, 0=号源不足, -1=Key不存在
     */
    public int tryDecrSlot(String arId) {
        try {
            Long result = stringRedisTemplate.execute(
                    slotDecrScript,
                    Collections.singletonList(CacheKeyConstants.slot(arId))
            );
            return result == null ? -1 : result.intValue();
        } catch (Exception e) {
            log.warn("Redis tryDecrSlot failed, fallback to DB. arId={}", arId, e);
            return -1;
        }
    }

    public void incrSlot(String arId) {
        try {
            stringRedisTemplate.opsForValue().increment(CacheKeyConstants.slot(arId));
        } catch (Exception e) {
            log.warn("Redis incrSlot failed. arId={}", arId, e);
        }
    }

    public Integer getSlot(String arId) {
        try {
            String value = stringRedisTemplate.opsForValue().get(CacheKeyConstants.slot(arId));
            return value == null ? null : Integer.valueOf(value);
        } catch (Exception e) {
            log.warn("Redis getSlot failed. arId={}", arId, e);
            return null;
        }
    }

    public void deleteSlot(String arId) {
        try {
            stringRedisTemplate.delete(CacheKeyConstants.slot(arId));
        } catch (Exception e) {
            log.warn("Redis deleteSlot failed. arId={}", arId, e);
        }
    }
}
