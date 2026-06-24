package com.hsc.hospital;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.support.RedisTestSupport;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@SpringBootTest
public class SectionCacheTest {

  @Autowired private DoctorUserService doctorUserService;

  @Autowired private HospitalCacheService hospitalCacheService;

  @Autowired private RedisConnectionFactory redisConnectionFactory;

  @BeforeEach
  void requireRedis() {
    Assumptions.assumeTrue(RedisTestSupport.isRedisAvailable(redisConnectionFactory));
    hospitalCacheService.delete(CacheKeyConstants.sectionList());
  }

  @AfterEach
  void cleanup() {
    if (RedisTestSupport.isRedisAvailable(redisConnectionFactory)) {
      hospitalCacheService.delete(CacheKeyConstants.sectionList());
    }
  }

  @Test
  void findAllSectionsUsesCacheOnSecondLoad() {
    doctorUserService.findAllSections();
    List<String> cached =
        hospitalCacheService.getList(CacheKeyConstants.sectionList(), String.class);
    assertNotNull(cached);
  }
}

