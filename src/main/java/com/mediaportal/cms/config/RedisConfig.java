package com.mediaportal.cms.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

/**
 * Простая конфигурация кэширования в Redis.
 * Задаёт время жизни записей в кэше и запрещает кэшировать null-значения.
 */
@Configuration
public class RedisConfig {

    public static final String ARTICLES_CACHE = "articles";
    public static final String VIDEOS_CACHE = "videos";
    public static final String PODCASTS_CACHE = "podcasts";

    @Bean
    public RedisCacheConfiguration cacheConfiguration(
            @Value("${app.cache.ttl-minutes:10}") long ttlMinutes) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(ttlMinutes))
                .disableCachingNullValues();
    }
}