package com.example.englishmate.util;

/**
 * Thời gian làm bài theo kỹ năng và trình độ (phút).
 * Chỉnh số ở đây là đổi thời gian cho toàn bộ đề cùng kỹ năng/trình độ.
 */
public final class ExamCatalog {
    private ExamCatalog() { }

    public static int minutesFor(String skill, String level) {
        boolean b1 = "B1".equals(level);
        switch (skill == null ? "" : skill) {
            case "LISTENING": return b1 ? 25 : 15;
            case "SPEAKING":  return b1 ? 15 : 10;
            case "READING":   return b1 ? 45 : 15;
            case "WRITING":   return b1 ? 30 : 20;
            default:          return 15;
        }
    }
}