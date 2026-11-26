package com.example.englishmate.util;

/** Thời lượng cho một đề thi tổng hợp đủ bốn kỹ năng. */
public final class ExamCatalog {
    private ExamCatalog() { }

    public static int minutesForLevel(String level) {
        if ("A1".equals(level) || "A2".equals(level)) return 90;
        return 120;
    }
}
