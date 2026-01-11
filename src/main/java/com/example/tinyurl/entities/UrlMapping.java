package com.example.tinyurl.entities;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.Id;


import java.time.LocalDateTime;

@Entity
@Table(name = "url_mappings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String longUrl;

    @Column(nullable = false)
    private Long clickCount = 0L;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;


    public UrlMapping(String shortCode, String longUrl, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.longUrl = longUrl;
        this.expiresAt = expiresAt;
        this.createdAt = LocalDateTime.now();
        this.clickCount = 0L;
    }

    private UrlMapping(Builder builder) {
        this.shortCode = builder.shortCode;
        this.longUrl = builder.longUrl;
        this.clickCount = builder.clickCount;
        this.createdAt = builder.createdAt;
        this.expiresAt = builder.expiresAt;
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    public void incrementClickCount() {
        this.clickCount++;
    }


    public static Builder builder() {
        return new Builder();
    }


    public static class Builder {
        private String shortCode;
        private String longUrl;
        private Long clickCount = 0L;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime expiresAt;

        public Builder shortCode(String shortCode) {
            this.shortCode = shortCode;
            return this;
        }

        public Builder longUrl(String longUrl) {
            this.longUrl = longUrl;
            return this;
        }

        public Builder expiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public UrlMapping build() {
            return new UrlMapping(this);
        }
    }










}
