package com.hsc.hospital;

import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.SlotLockService;
import com.hsc.hospital.support.RedisTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SlotLockServiceTest {

    private static final String AR_ID = "lock-test-ar-001";

    @Autowired
    private SlotLockService slotLockService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedisConnectionFactory redisConnectionFactory;

    @BeforeEach
    void requireRedis() {
        Assumptions.assumeTrue(RedisTestSupport.isRedisAvailable(redisConnectionFactory));
        stringRedisTemplate.delete(CacheKeyConstants.slotLock(AR_ID));
    }

    @AfterEach
    void cleanup() {
        if (RedisTestSupport.isRedisAvailable(redisConnectionFactory)) {
            stringRedisTemplate.delete(CacheKeyConstants.slotLock(AR_ID));
        }
    }

    @Test
    void tryLock_allowsSingleHolder() {
        assertTrue(slotLockService.tryLock(AR_ID));
        assertFalse(slotLockService.tryLock(AR_ID));
        slotLockService.unlock(AR_ID);
        assertTrue(slotLockService.tryLock(AR_ID));
        slotLockService.unlock(AR_ID);
    }

    @Test
    void unlock_onlyReleasesOwnToken() throws InterruptedException {
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger secondAcquire = new AtomicInteger();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            executor.submit(() -> {
                assertTrue(slotLockService.tryLock(AR_ID));
                locked.countDown();
                try {
                    release.await(3, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                slotLockService.unlock(AR_ID);
            });

            assertTrue(locked.await(3, TimeUnit.SECONDS));
            assertFalse(slotLockService.tryLock(AR_ID));
            release.countDown();

            executor.submit(() -> {
                if (slotLockService.tryLock(AR_ID)) {
                    secondAcquire.incrementAndGet();
                    slotLockService.unlock(AR_ID);
                }
            }).get(3, TimeUnit.SECONDS);

            assertEquals(1, secondAcquire.get());
        } catch (Exception e) {
            throw new AssertionError(e);
        } finally {
            executor.shutdownNow();
        }
    }
}
