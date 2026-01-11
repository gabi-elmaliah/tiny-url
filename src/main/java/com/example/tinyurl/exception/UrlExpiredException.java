package com.example.tinyurl.exception;

public class UrlExpiredException extends RuntimeException {

    public UrlExpiredException(String shortCode) {
        super("Short URL expired: " + shortCode);
    }
}
