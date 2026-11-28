package com.example.englishmate.util;

import java.util.Locale;

/** Thông tin về đề thi thử: loại đề, thời gian, tên hiển thị và điểm ước tính. Mã đề dạng TOEIC_A2_01 / IELTS_C1_04. */
public final class ExamCatalog {
    private ExamCatalog() { }

    public static boolean isIelts(String examId) {
        return examId != null && examId.startsWith("IELTS_");
    }

    public static String typeName(String examId) {
        return isIelts(examId) ? "IELTS" : "TOEIC";
    }

    /** Thời gian làm bài (phút). */
    public static int minutesFor(String examId) {
        return isIelts(examId) ? 35 : 20;
    }

    /** Số đề: phần cuối của mã đề, ví dụ "03". */
    public static String examNumber(String examId) {
        return examId.substring(examId.lastIndexOf('_') + 1);
    }

    public static String title(String examId, String level) {
        return typeName(examId) + " Mini Test · " + level + " · Đề " + examNumber(examId);
    }

    /** Mô tả ngắn cấu trúc đề, dùng trong danh sách đề. */
    public static String description(String examId) {
        if (isIelts(examId)) return "18 câu + 1 bài viết · Nghe, Đọc, Viết · " + minutesFor(examId) + " phút";
        return "24 câu · Nghe (12) + Đọc (12) · " + minutesFor(examId) + " phút";
    }

    /** Điểm ước tính theo thang của kỳ thi (chỉ phần trắc nghiệm, mang tính tham khảo). */
    public static String estimate(String examId, int correct, int total) {
        if (total <= 0) return "";
        double pct = correct * 1.0 / total;
        if (isIelts(examId)) {
            double[][] map = {{0.95, 9.0}, {0.88, 8.5}, {0.80, 8.0}, {0.73, 7.5}, {0.65, 7.0}, {0.57, 6.5},
                    {0.48, 6.0}, {0.40, 5.5}, {0.32, 5.0}, {0.25, 4.5}, {0.18, 4.0}, {0.10, 3.5}};
            for (double[] m : map) {
                if (pct >= m[0]) return String.format(Locale.US, "IELTS ước tính: band %.1f (chưa tính bài viết)", m[1]);
            }
            return "IELTS ước tính: dưới band 3.5 (chưa tính bài viết)";
        }
        int score = 10 + (int) Math.round(pct * 980);
        score = Math.min(990, Math.max(10, Math.round(score / 5f) * 5));
        return "TOEIC ước tính: " + score + " / 990";
    }
}