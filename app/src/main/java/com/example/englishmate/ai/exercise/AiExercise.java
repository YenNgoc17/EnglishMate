package com.example.englishmate.ai.exercise;

import java.util.List;

public class AiExercise {
    public static final String MCQ = "mcq";
    public static final String FILL = "fill";
    public static final String DICTATION = "dictation";
    public static final String ORDER = "order";

    public String title;
    public String topic;
    public String level;

    public boolean fallback;
    public List<Question> questions;

    public static class Question {
        public String type;
        public String prompt;
        public List<String> options;
        public List<String> optionsVi;
        public int correctIndex;
        public String answer;
        public String translation;
        public String emoji;
        public String explanation;

        public String kind() {
            return type == null || type.isEmpty() ? MCQ : type;
        }

        public String correctText() {
            if (MCQ.equals(kind())) {
                return options != null && correctIndex >= 0 && correctIndex < options.size()
                        ? options.get(correctIndex) : "";
            }
            return answer == null ? "" : answer;
        }

        public boolean isValid() {
            switch (kind()) {
                case MCQ:
                    return prompt != null && options != null && options.size() == 4
                            && correctIndex >= 0 && correctIndex < 4;
                case FILL:
                    return prompt != null && answer != null && !answer.isEmpty();
                case DICTATION:
                    return answer != null && !answer.isEmpty();
                case ORDER:
                    return answer != null && !answer.isEmpty() && options != null && options.size() >= 3;
                default:
                    return false;
            }
        }
    }
}
