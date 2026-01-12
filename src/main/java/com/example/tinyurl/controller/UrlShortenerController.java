package com.example.tinyurl.controller;

import com.example.tinyurl.dto.CreateShortUrlRequest;
import com.example.tinyurl.dto.CreateShortUrlResponse;
import com.example.tinyurl.entities.UrlMapping;
import com.example.tinyurl.mappers.UrlMappingMapper;
import com.example.tinyurl.service.UrlShorteningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;


import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class UrlShortenerController {

    private final UrlShorteningService service;
    @Value("${app.base-url}")
    private String baseUrl;

    @PostMapping("/api/urls")
    public ResponseEntity<CreateShortUrlResponse> createShortUrl(
            @Valid @RequestBody CreateShortUrlRequest request) {


        UrlMapping mapping = service.createShortUrl(
                request.getLongUrl(),
                request.getExpiresAt()
        );

        CreateShortUrlResponse response =
                UrlMappingMapper.toCreateResponse(mapping, baseUrl);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {





        UrlMapping mapping = service.getByShortCode(shortCode);

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(mapping.getLongUrl()));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }






}
