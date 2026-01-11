package com.example.tinyurl.mappers;

import com.example.tinyurl.dto.CreateShortUrlResponse;
import com.example.tinyurl.entities.UrlMapping;

public class UrlMappingMapper {

    private UrlMappingMapper() {
        // prevent instantiation
    }

    public static CreateShortUrlResponse toCreateResponse(UrlMapping mapping, String baseUrl) {
        String shortUrl = baseUrl + mapping.getShortCode();
        return new CreateShortUrlResponse(shortUrl);
    }
}
