package com.example.tinyurl.service;

import com.example.tinyurl.entities.UrlMapping;
import com.example.tinyurl.exception.UrlNotFoundException;
import com.example.tinyurl.repository.UrlMappingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlShorteningServiceTest {


    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private UrlMappingRepository repository;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private UrlShorteningService service;

    @BeforeEach
    void setUp() {

        when(valueOperations.get(anyString())).thenReturn(null);
    }



    @Test
    void getByShortCode_whenExists_returnsMapping() {

        UrlMapping mapping = UrlMapping.builder()
                .shortCode("abc123")
                .longUrl("https://google.com")
                .build();

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("abc123")).thenReturn(null);

        when(repository.findByShortCode("abc123"))
                .thenReturn(Optional.of(mapping));

        UrlMapping result = service.getByShortCode("abc123");

        assertEquals("https://google.com", result.getLongUrl());
    }


    @Test
    void getByShortCode_whenNotExists_throwsException() {
        when(repository.findByShortCode("missing"))
                .thenReturn(Optional.empty());

        assertThrows(
                UrlNotFoundException.class,
                () -> service.getByShortCode("missing")
        );
        verify(repository).findByShortCode("missing");
    }

    @Test
    void createShortUrl_savesMapping() {
        when(repository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(repository.save(any(UrlMapping.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UrlMapping result = service.createShortUrl("https://google.com", null);

        assertEquals("https://google.com", result.getLongUrl());
        verify(repository).save(any(UrlMapping.class));
    }



}
