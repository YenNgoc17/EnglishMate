package com.englishmate.backend.controller;

import com.englishmate.backend.dto.LiveTokenResponse;
import com.englishmate.backend.service.GeminiLiveTokenService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/live")
public class LiveTokenController {
    private final GeminiLiveTokenService tokenService;

    public LiveTokenController(GeminiLiveTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/token")
    public LiveTokenResponse createToken() {
        return tokenService.createToken();
    }
}
