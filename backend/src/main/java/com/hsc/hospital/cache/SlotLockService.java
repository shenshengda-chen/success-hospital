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
import java.time.Duration;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlotLockService {

    private static final long LOCK_LEASE_SECONDS = 10L;
    private static final long LOCK_WAIT_MILLIS = 3000L;
    private static final long LOCK_RETRY_INTERVAL_MILLIS = 50L;

    private final StringRedisTemplate stringRedisTemplate;

    private final ThreadLocal<String> lockTokenHolder = new ThreadLocal<>();
    private final ThreadLocal<String> lockedArIdHolder = new ThreadLocal<>();

    private DefaultRedisScript<Long> unlockScript;

    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("lua/slot_unlock.lua");
            String script = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            unlockScript = new DefaultRedisScript<>();
            unlockScript.setScriptText(script);
            unlockScript.setResultType(Long.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load slot_unlock.lua", e);
        }
    }

    public boolean tryLock(String arId) {
        String lockKey = CacheKeyConstants.slotLock(arId);
        String token = UUID.randomUUID().toString();
        long deadline = System.currentTimeMillis() + LOCK_WAIT_MILLIS;

        while (System.currentTimeMillis() < deadline) {
            try {
                Boolean acquired = stringRedisTemplate.opsForValue().setIfAbsent(
                        lockKey,
                        token,
                        Duration.ofSeconds(LOCK_LEASE_SECONDS)
                );
                if (Boolean.TRUE.equals(acquired)) {
                    lockTokenHolder.set(token);
                    lockedArIdHolder.set(arId);
                    return true;
                }
            } catch (Exception e) {
                log.warn("Redis tryLock failed. arId={}", arId, e);
                return false;
            }
            try {
                TimeUnit.MILLISECONDS.sleep(LOCK_RETRY_INTERVAL_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    public void unlock(String arId) {
        String token = lockTokenHolder.get();
        String lockedArId = lockedArIdHolder.get();
        if (token == null || lockedArId == null || !lockedArId.equals(arId)) {
            return;
        }
        try {
            stringRedisTemplate.execute(
                    unlockScript,
                    Collections.singletonList(CacheKeyConstants.slotLock(arId)),
                    token
            );
        } catch (Exception e) {
            log.warn("Redis unlock failed. arId={}", arId, e);
        } finally {
            lockTokenHolder.remove();
            lockedArIdHolder.remove();
        }
    }

    public void deleteLock(String arId) {
        try {
            stringRedisTemplate.delete(CacheKeyConstants.slotLock(arId));
        } catch (Exception e) {
            log.warn("Redis deleteLock failed. arId={}", arId, e);
        }
    }
}
