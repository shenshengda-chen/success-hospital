package com.hsc.hospital;

import com.hsc.hospital.cache.AcquireSlotResult;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.cache.SlotLockService;
import com.hsc.hospital.cache.SlotSnapshot;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.support.RedisTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class SlotCacheServiceTest {

  private static final String AR_ID = "cache-test-slot-001";
  private static final String AR_TIME = "2099-12-31";

  @Autowired
  private SlotCacheService slotCacheService;

  @Autowired
  private SlotLockService slotLockService;

  @Autowired
  private RedisConnectionFactory redisConnectionFactory;

  @BeforeEach
  void requireRedis() {
    Assumptions.assumeTrue(RedisTestSupport.isRedisAvailable(redisConnectionFactory));
    slotCacheService.deleteSlot(AR_ID);
    slotLockService.deleteLock(AR_ID);
  }

  @AfterEach
  void cleanup() {
    if (RedisTestSupport.isRedisAvailable(redisConnectionFactory)) {
      slotCacheService.deleteSlot(AR_ID);
      slotLockService.deleteLock(AR_ID);
    }
  }

  @Test
  void tryDecrSlot_returnsNegativeOneWhenKeyMissing() {
    assertEquals(-1, slotCacheService.tryDecrSlot(AR_ID));
  }

  @Test
  void tryDecrSlot_decrementsAndRejectsWhenEmpty() {
    slotCacheService.initSlot(AR_ID, 1);
    assertEquals(1, slotCacheService.tryDecrSlot(AR_ID));
    assertEquals(0, slotCacheService.getSlot(AR_ID));
    assertEquals(0, slotCacheService.tryDecrSlot(AR_ID));
  }

  @Test
  void incrSlot_restoresRemainingSlots() {
    slotCacheService.initSlot(AR_ID, 2);
    slotCacheService.tryDecrSlot(AR_ID);
    slotCacheService.incrSlot(AR_ID);
    assertEquals(2, slotCacheService.getSlot(AR_ID));
  }

  @Test
  void setSlotIfAbsentWithTtl_doesNotOverwriteExistingValue() {
    slotCacheService.initSlot(AR_ID, 3);
    assertEquals(false, slotCacheService.setSlotIfAbsentWithTtl(AR_ID, 99, 3600));
    assertEquals(3, slotCacheService.getSlot(AR_ID));
  }

  @Test
  void acquireSlot_usesFastPathWhenCacheExists() {
    slotCacheService.initSlot(AR_ID, 2);
    AtomicInteger loaderCalls = new AtomicInteger();

    AcquireSlotResult result = slotCacheService.acquireSlot(AR_ID, id -> {
      loaderCalls.incrementAndGet();
      return new SlotSnapshot(2, AR_TIME, new Arrange());
    });

    assertTrue(result.isSuccess());
    assertEquals(0, loaderCalls.get());
    assertEquals(1, slotCacheService.getSlot(AR_ID));
  }

  @Test
  void acquireSlot_loadsFromLoaderWhenCacheMissing() {
    Arrange arrange = new Arrange();
    arrange.setArId(AR_ID);
    arrange.setArTime(AR_TIME);
    arrange.setRemainingSlots(2);

    AcquireSlotResult result = slotCacheService.acquireSlot(AR_ID, id -> SlotSnapshot.from(arrange));

    assertTrue(result.isSuccess());
    assertNotNull(result.getArrange());
    assertEquals(1, slotCacheService.getSlot(AR_ID));
  }

  @Test
  void calcTtlSeconds_usesEndOfAppointmentDay() {
    long ttl = SlotCacheService.calcTtlSeconds(AR_TIME);
    assertTrue(ttl > 0);
  }
}
