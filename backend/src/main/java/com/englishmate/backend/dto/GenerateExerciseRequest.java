package com.englishmate.backend.dto;

import java.util.List;

public record GenerateExerciseRequest(
        String topic,
        String level,
        String type,
        String format,
        int count,
        boolean focusMistakes,
        List<String> weakItems
) { }
