package com.hsc.hospital;

import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.support.RedisTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class SlotCacheServiceTest {

  private static final String AR_ID = "cache-test-slot-001";

  @Autowired
  private SlotCacheService slotCacheService;

  @Autowired
  private HospitalCacheService hospitalCacheService;

  @Autowired
  private RedisConnectionFactory redisConnectionFactory;

  @BeforeEach
  void requireRedis() {
    Assumptions.assumeTrue(RedisTestSupport.isRedisAvailable(redisConnectionFactory));
    slotCacheService.deleteSlot(AR_ID);
  }

  @AfterEach
  void cleanup() {
    if (RedisTestSupport.isRedisAvailable(redisConnectionFactory)) {
      slotCacheService.deleteSlot(AR_ID);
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
}
