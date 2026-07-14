package com.example.urlshortener.service;

import com.example.urlshortener.Base62;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.entity.UrlMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlMappingRepository repository;
    private final StringRedisTemplate redis;


    public UrlMapping createShortUrl(String longUrl) {
        UrlMapping mapping = UrlMapping.builder()
                .longUrl(longUrl)
                .build();
        mapping = repository.save(mapping);
        String code = Base62.encode(mapping.getId());
        mapping.setShortCode(code);
        return repository.save(mapping);
    }

    public String getLongUrl(String shortCode) {
        String cacheKey = "url:" + shortCode;

        redis.opsForValue().increment("clicks:" + shortCode);


        String cached = redis.opsForValue().get(cacheKey);
        if (cached != null) {
            redis.expire(cacheKey, Duration.ofHours(1));
            return cached;
        }

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Kod tapilmadi: " + shortCode));
        String longUrl = mapping.getLongUrl();

        redis.opsForValue().set(cacheKey, longUrl, Duration.ofHours(1));
        return longUrl;
    }

}
