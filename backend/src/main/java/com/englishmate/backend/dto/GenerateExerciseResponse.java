package com.englishmate.backend.dto;

import java.util.List;

public record GenerateExerciseResponse(
        String title,
        String topic,
        String level,
        boolean fallback,
        List<ExerciseQuestion> questions
) { }
