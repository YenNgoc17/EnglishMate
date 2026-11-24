package com.englishmate.backend.controller;

import com.englishmate.backend.dto.GenerateExerciseRequest;
import com.englishmate.backend.dto.GenerateExerciseResponse;
import com.englishmate.backend.service.AiExerciseService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/exercises")
public class ExerciseController {
    private final AiExerciseService exerciseService;

    public ExerciseController(AiExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @PostMapping
    public GenerateExerciseResponse generate(@RequestBody GenerateExerciseRequest request) {
        return exerciseService.generate(request);
    }
}
