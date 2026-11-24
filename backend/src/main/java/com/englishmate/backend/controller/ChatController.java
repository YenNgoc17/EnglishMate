package com.englishmate.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class ChatController {
    @Value("${gemini.api.key:}")
    private String apiKey;

    @GetMapping("/health")
    public HealthResponse checkHealth() {
        return new HealthResponse(
                "UP",
                apiKey != null && !apiKey.isBlank(),
                "gemini-live"
        );
    }

    public record HealthResponse(String status, boolean geminiConfigured, String provider) {
    }
}
