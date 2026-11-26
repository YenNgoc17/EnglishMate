package com.englishmate.backend.controller;

import com.englishmate.backend.dto.WritingEvaluateRequest;
import com.englishmate.backend.dto.WritingEvaluateResponse;
import com.englishmate.backend.service.AiWritingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/writing")
public class WritingController {
    private final AiWritingService writingService;

    public WritingController(AiWritingService writingService) {
        this.writingService = writingService;
    }

    @PostMapping("/evaluate")
    public WritingEvaluateResponse evaluate(@RequestBody WritingEvaluateRequest request) {
        return writingService.evaluate(request);
    }
}
