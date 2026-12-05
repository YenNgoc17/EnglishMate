package com.example.englishmate.ui.ai;

import com.example.englishmate.ai.exercise.AiExercise;

import java.util.Locale;

final class AiAnswerChecker {
    private AiAnswerChecker() {
    }

    static boolean isCorrect(String user, String expected) {
        return normalize(user).equals(normalize(expected));
    }

    static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT)
                .replace('’', '\'')
                .replaceAll("[^a-z0-9' ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    static String mistakeKey(AiExercise.Question q) {
        if (AiExercise.MCQ.equals(q.kind())) {
            String p = q.prompt == null ? "" : q.prompt.trim();
            if (p.length() > 70) p = p.substring(0, 70);
            return q.correctText() + " — " + p;
        }
        return q.answer;
    }
}
