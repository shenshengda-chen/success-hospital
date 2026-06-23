package com.hsc.hospital.cache;

import com.hsc.hospital.common.exception.OperationFailedException;
import com.hsc.hospital.entity.po.Arrange;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlotCacheService {

    private final StringRedisTemplate stringRedisTemplate;
    private final SlotLockService slotLockService;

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

    public void initSlotWithTtl(String arId, int remaining, long ttlSeconds) {
        if (ttlSeconds <= 0) {
            return;
        }
        try {
            stringRedisTemplate.opsForValue().set(
                    CacheKeyConstants.slot(arId),
                    String.valueOf(remaining),
                    Duration.ofSeconds(ttlSeconds)
            );
        } catch (Exception e) {
            log.warn("Redis initSlotWithTtl failed. arId={}", arId, e);
        }
    }

    public boolean setSlotIfAbsentWithTtl(String arId, int remaining, long ttlSeconds) {
        if (ttlSeconds <= 0) {
            return false;
        }
        try {
            Boolean created = stringRedisTemplate.opsForValue().setIfAbsent(
                    CacheKeyConstants.slot(arId),
                    String.valueOf(remaining),
                    Duration.ofSeconds(ttlSeconds)
            );
            return Boolean.TRUE.equals(created);
        } catch (Exception e) {
            log.warn("Redis setSlotIfAbsentWithTtl failed. arId={}", arId, e);
            return false;
        }
    }

    public static long calcTtlSeconds(String arTime) {
        LocalDateTime deadline = LocalDate.parse(arTime).atTime(23, 59, 59);
        return Duration.between(LocalDateTime.now(), deadline).getSeconds();
    }

    /**
     * 缓存双检 + tryLock 懒加载号源并原子扣减。
     *
     * @return slotResult 1=扣减成功, 0=号源不足；arrange 仅在锁内加载 DB 时不为 null
     */
    public AcquireSlotResult acquireSlot(String arId, SlotLoader loader) {
        int slotResult = tryDecrSlot(arId);
        if (slotResult != -1) {
            return new AcquireSlotResult(slotResult, null);
        }

        if (!slotLockService.tryLock(arId)) {
            throw new OperationFailedException("系统繁忙，请稍后重试");
        }
        try {
            slotResult = tryDecrSlot(arId);
            if (slotResult != -1) {
                return new AcquireSlotResult(slotResult, null);
            }

            SlotSnapshot snapshot = loader.load(arId);
            Arrange arrange = snapshot.getArrange();
            long ttl = calcTtlSeconds(snapshot.getArTime());
            if (ttl <= 0 || snapshot.getRemaining() <= 0) {
                return new AcquireSlotResult(0, arrange);
            }

            setSlotIfAbsentWithTtl(arId, snapshot.getRemaining(), ttl);
            slotResult = tryDecrSlot(arId);
            return new AcquireSlotResult(slotResult, arrange);
        } finally {
            slotLockService.unlock(arId);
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
