package com.englishmate.backend.controller;

import com.englishmate.backend.dto.TranslateRequest;
import com.englishmate.backend.dto.TranslateResponse;
import com.englishmate.backend.service.AiTranslateService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/translate")
public class TranslateController {
    private final AiTranslateService translateService;

    public TranslateController(AiTranslateService translateService) {
        this.translateService = translateService;
    }

    @PostMapping
    public TranslateResponse translate(@RequestBody TranslateRequest request) {
        return translateService.translate(request);
    }
}
