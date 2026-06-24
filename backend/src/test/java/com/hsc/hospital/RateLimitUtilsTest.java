package com.hsc.hospital;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hsc.hospital.aspect.util.RateLimitUtils;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RateLimitUtilsTest {

  @Test
  void tryAcquireExhaustsWithinSameBucket() {
    String bucketKey = "utils.exhausts:pId:" + UUID.randomUUID();
    assertTrue(RateLimitUtils.tryAcquire(bucketKey, 2));
    assertTrue(RateLimitUtils.tryAcquire(bucketKey, 2));
    assertFalse(RateLimitUtils.tryAcquire(bucketKey, 2));
  }

  @Test
  void tryAcquireIsolatedAcrossUsers() {
    String user1Key = "utils.isolated:pId:1:" + UUID.randomUUID();
    String user2Key = "utils.isolated:pId:2:" + UUID.randomUUID();

    assertTrue(RateLimitUtils.tryAcquire(user1Key, 1));
    assertFalse(RateLimitUtils.tryAcquire(user1Key, 1));

    assertTrue(RateLimitUtils.tryAcquire(user2Key, 1));
  }

  @Test
  void tryAcquireRecoversAfterWait() throws InterruptedException {
    String bucketKey = "utils.recover:pId:" + UUID.randomUUID();
    assertTrue(RateLimitUtils.tryAcquire(bucketKey, 1));
    assertFalse(RateLimitUtils.tryAcquire(bucketKey, 1));

    Thread.sleep(1100L);
    assertTrue(RateLimitUtils.tryAcquire(bucketKey, 1));
  }
}

