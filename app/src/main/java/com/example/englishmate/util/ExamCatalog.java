package com.example.englishmate.util;

import com.example.englishmate.data.entity.ExamInfo;

import java.util.Locale;

/** Thông tin về đề thi thử: loại đề, thời gian, tên hiển thị và điểm ước tính. Mã đề dạng TOEIC_A2_01 / IELTS_C1_04. */
public final class ExamCatalog {
    private ExamCatalog() { }

    public static final String TOEIC = "TOEIC";
    public static final String IELTS = "IELTS";

    public static boolean isIelts(String examId) {
        return examId != null && examId.startsWith("IELTS_");
    }

    public static String typeName(String examId) {
        return isIelts(examId) ? IELTS : TOEIC;
    }

    /**
     * Thời gian làm bài (phút), tính theo số câu thật của đề để không bao giờ lệch với nội dung:
     * TOEIC ~0,8 phút/câu; IELTS ~1 phút/câu trắc nghiệm + 10 phút cho mỗi bài viết. Làm tròn lên bội số của 5.
     */
    public static int minutesFor(String examId, int mcq, int essays) {
        double raw = isIelts(examId) ? mcq * 1.0 + essays * 10.0 : mcq * 0.8;
        return Math.max(5, (int) Math.ceil(raw / 5.0) * 5);
    }

    public static int minutesFor(ExamInfo info) {
        return minutesFor(info.examId, info.mcq(), info.essays);
    }

    /** Số đề: phần cuối của mã đề, ví dụ "03". */
    public static String examNumber(String examId) {
        return examId.substring(examId.lastIndexOf('_') + 1);
    }

    public static String title(String examId, String level) {
        return typeName(examId) + " Mini Test · " + level + " · Đề " + examNumber(examId);
    }

    /** Cấu trúc đề, ví dụ "Nghe 16 · Đọc 20" hoặc "Nghe 10 · Đọc 20 · Viết 1 bài". */
    public static String structure(ExamInfo info) {
        StringBuilder sb = new StringBuilder();
        if (info.listening > 0) sb.append("Nghe ").append(info.listening);
        if (info.reading > 0) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("Đọc ").append(info.reading);
        }
        if (info.essays > 0) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("Viết ").append(info.essays).append(" bài");
        }
        return sb.toString();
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