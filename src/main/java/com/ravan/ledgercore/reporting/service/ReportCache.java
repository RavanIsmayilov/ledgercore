package com.ravan.ledgercore.reporting.service;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Supplier;

@Component
public class ReportCache {

    private static final Logger log = LoggerFactory.getLogger(ReportCache.class);
    private static final Duration DEFAULT_TTL = Duration.ofSeconds(30);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ReportCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> T getOrCompute(String key, JavaType type, Supplier<T> loader) {
        String cacheKey = "report:" + key;
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, type);
            }
        } catch (Exception ex) {
            log.warn("Report cache read failed for {}: {}", cacheKey, ex.getMessage());
        }

        T value = loader.get();

        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(value), DEFAULT_TTL);
        } catch (Exception ex) {
            log.warn("Report cache write failed for {}: {}", cacheKey, ex.getMessage());
        }
        return value;
    }
}
