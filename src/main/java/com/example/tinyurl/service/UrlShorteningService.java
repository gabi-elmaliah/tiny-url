package com.example.tinyurl.service;

import com.example.tinyurl.entities.UrlMapping;
import com.example.tinyurl.exception.UrlExpiredException;
import com.example.tinyurl.exception.UrlNotFoundException;
import com.example.tinyurl.repository.UrlMappingRepository;
import com.example.tinyurl.utils.ShortCodeGenerator;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class UrlShorteningService {


    private final UrlMappingRepository repository;
    private final StringRedisTemplate redisTemplate;


    @Autowired
    public UrlShorteningService(UrlMappingRepository repository,StringRedisTemplate redisTemplate) {
        this.repository = repository;
        this.redisTemplate=redisTemplate;
    }

    public UrlMapping createShortUrl(String longUrl, LocalDateTime expiresAt) {
        String shortCode;

        // ensure uniqueness
        do {
            shortCode = ShortCodeGenerator.generate();
        } while (repository.existsByShortCode(shortCode));

        // add builder instead of constructor
        UrlMapping mapping = UrlMapping.builder()
                .shortCode(shortCode)
                .longUrl(longUrl)
                .expiresAt(expiresAt)
                .build();

        return repository.save(mapping);
    }

    @Transactional
    public UrlMapping getByShortCode(String shortCode) {


        String cachedLongUrl = redisTemplate.opsForValue().get(shortCode);

        if (cachedLongUrl != null) {


            return UrlMapping.builder()
                    .shortCode(shortCode)
                    .longUrl(cachedLongUrl)
                    .build();
        }


        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (mapping.isExpired()) {
            throw new UrlExpiredException(shortCode);
        }


        cacheShortCode(mapping);

        mapping.incrementClickCount();
        return mapping;
    }


    private void cacheShortCode(UrlMapping mapping) {


        String shortCode = mapping.getShortCode();
        String longUrl = mapping.getLongUrl();
        LocalDateTime expiresAt = mapping.getExpiresAt();
        System.out.println("Caching shortCode=" + shortCode);


        if (expiresAt == null) {

            redisTemplate.opsForValue().set(shortCode, longUrl);
            return;
        }


        long ttlSeconds = Duration.between(
                LocalDateTime.now(),
                expiresAt
        ).getSeconds();


        if (ttlSeconds <= 0) {
            return;
        }

        redisTemplate.opsForValue()
                .set(shortCode, longUrl, ttlSeconds, TimeUnit.SECONDS);
    }




}
