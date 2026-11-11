package com.englishmate.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class ChatController {

    @Value("${gemini.api.key}")
    private String apiKey;

    @GetMapping("/health")
    public String checkHealth() {
        if (apiKey != null && !apiKey.contains("YOUR_FALLBACK_KEY")) {
            return "Backend EnglishMate AI đang chạy tốt";
        }
        return "Backend đang chạy, nhưng chưa thiết lập biến môi trường GEMINI_API_KEY";
    }
}