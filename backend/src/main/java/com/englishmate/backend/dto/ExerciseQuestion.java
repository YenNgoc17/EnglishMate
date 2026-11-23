package com.englishmate.backend.dto;

import java.util.List;

public record ExerciseQuestion(
        String type,
        String prompt,
        List<String> options,
        List<String> optionsVi,
        int correctIndex,
        String answer,
        String translation,
        String emoji,
        String explanation
) { }
