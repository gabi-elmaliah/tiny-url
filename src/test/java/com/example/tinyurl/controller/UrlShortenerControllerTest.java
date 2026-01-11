package com.example.tinyurl.controller;

import com.example.tinyurl.controller.UrlShortenerController;
import com.example.tinyurl.entities.UrlMapping;
import com.example.tinyurl.service.UrlShorteningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlShortenerController.class)
class UrlShortenerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlShorteningService service;

    @Test
    void createShortUrl_returns201() throws Exception {

        UrlMapping mapping = UrlMapping.builder()
                .shortCode("abc123")
                .longUrl("https://example.com")
                .build();

        when(service.createShortUrl(any(), any()))
                .thenReturn(mapping);

        mockMvc.perform(post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "longUrl": "https://example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8080/abc123"));
    }
}
