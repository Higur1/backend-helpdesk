package io.github.higur.helpdesk.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CacheConfigTest {

    private final CacheConfig cacheConfig = new CacheConfig();

    @Test
    void cacheEntriesExpireAfterFiveMinutes() {
        RedisCacheConfiguration configuration = cacheConfig.cacheConfiguration();

        assertEquals(Duration.ofMinutes(5), configuration.getTtl());
        assertFalse(configuration.getAllowCacheNullValues());
    }

    @Test
    void errorHandlerNeverPropagatesCacheFailures() {
        CacheErrorHandler handler = cacheConfig.errorHandler();
        Cache cache = mock(Cache.class);
        when(cache.getName()).thenReturn("customers");
        RuntimeException failure = new RuntimeException("redis unavailable");

        assertDoesNotThrow(() -> handler.handleCacheGetError(failure, cache, true));
        assertDoesNotThrow(() -> handler.handleCachePutError(failure, cache, true, "value"));
        assertDoesNotThrow(() -> handler.handleCacheEvictError(failure, cache, true));
        assertDoesNotThrow(() -> handler.handleCacheClearError(failure, cache));
    }
}