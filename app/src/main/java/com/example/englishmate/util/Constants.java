package com.example.englishmate.util;

public final class Constants {
    private Constants() { }

    public static final String ALL = "ALL";

    public static final String[] WORD_TOPICS = {"Học tập", "Công việc", "Du lịch", "Giao tiếp"};
    public static final String[] QUIZ_TOPICS = {"Từ vựng", "Ngữ pháp"};

    public static final String EXTRA_WORD_ID = "extra_word_id";
    public static final String EXTRA_LESSON_ID = "extra_lesson_id";
    public static final String EXTRA_TOPIC = "extra_topic";
    public static final String EXTRA_COUNT = "extra_count";
    public static final String EXTRA_QUESTION_IDS = "extra_question_ids";
    public static final String EXTRA_ANSWERS = "extra_answers";
    public static final String EXTRA_DURATION = "extra_duration";

    /** Thêm mục "Tất cả" vào đầu mảng (dùng cho Spinner lọc). */
    public static String[] withAll(String[] items) {
        String[] out = new String[items.length + 1];
        out[0] = "Tất cả";
        System.arraycopy(items, 0, out, 1, items.length);
        return out;
    }
}