package com.example.tinyurl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDateTime;


public class CreateShortUrlRequest {
    @NotBlank
    @Size(max = 2048)
    private String longUrl;


    private LocalDateTime expiresAt;

    public String getLongUrl() {
        return longUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}
