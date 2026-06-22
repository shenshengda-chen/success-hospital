package com.hsc.hospital.support;

import org.springframework.data.redis.connection.RedisConnectionFactory;

public final class RedisTestSupport {

    private RedisTestSupport() {
    }

    public static boolean isRedisAvailable(RedisConnectionFactory connectionFactory) {
        try {
            connectionFactory.getConnection().ping();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
