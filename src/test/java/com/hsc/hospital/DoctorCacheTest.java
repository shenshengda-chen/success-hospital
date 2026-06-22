package com.hsc.hospital;

import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.support.RedisTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
public class DoctorCacheTest {

  private static final String SECTION = "神经内科";

  @Autowired
  private DoctorUserService doctorUserService;

  @Autowired
  private HospitalCacheService hospitalCacheService;

  @Autowired
  private CacheEvictService cacheEvictService;

  @Autowired
  private RedisConnectionFactory redisConnectionFactory;

  @BeforeEach
  void requireRedis() {
    Assumptions.assumeTrue(RedisTestSupport.isRedisAvailable(redisConnectionFactory));
    cacheEvictService.evictDoctorBySection(SECTION);
  }

  @AfterEach
  void cleanup() {
    if (RedisTestSupport.isRedisAvailable(redisConnectionFactory)) {
      cacheEvictService.evictDoctorBySection(SECTION);
    }
  }

  @Test
  void findDoctorBySection_populatesCacheAndEvicts() {
    DoctorListVo first = doctorUserService.findDoctorBySection(SECTION);
    assertNotNull(first);

    DoctorListVo cached = hospitalCacheService.get(
        CacheKeyConstants.doctorBySection(SECTION),
        DoctorListVo.class
    );
    assertNotNull(cached);

    cacheEvictService.evictDoctorBySection(SECTION);
    assertNull(hospitalCacheService.get(CacheKeyConstants.doctorBySection(SECTION), DoctorListVo.class));
  }
}
