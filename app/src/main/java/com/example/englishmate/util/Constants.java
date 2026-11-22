package com.example.englishmate.util;

public final class Constants {
    private Constants() { }

    public static final String ALL = "ALL";
    public static final String[] WORD_TOPICS = {"Học tập", "Công việc", "Du lịch", "Giao tiếp"};
    public static final String[] WORD_POS = {"noun", "verb", "adjective", "adverb"};
    public static final String EXTRA_WORD_ID = "extra_word_id";

    /** Thêm mục "Tất cả" vào đầu mảng (dùng cho Spinner lọc). */
    public static String[] withAll(String[] items) {
        String[] out = new String[items.length + 1];
        out[0] = "Tất cả";
        System.arraycopy(items, 0, out, 1, items.length);
        return out;
    }
}