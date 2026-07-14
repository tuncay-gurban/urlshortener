package com.example.urlshortener.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimiter {

    private final StringRedisTemplate redis;

    private static final int MAX_REQUEST = 10;

    public boolean isAllowed(String ip) {
        String key = "rate:" + ip;

        Long count = redis.opsForValue().increment(key);

        if (count != null && count == 1) {
            redis.expire(key, Duration.ofMinutes(1));
        }
        return count != null && count <= MAX_REQUEST;
    }
}
