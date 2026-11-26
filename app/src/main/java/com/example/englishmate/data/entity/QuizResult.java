package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** Bảng quiz_results: lịch sử làm bài (lưu cả đáp án đã chọn để xem lại). */
@Entity(tableName = "quiz_results")
public class QuizResult {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String topic = "";
    public int totalQuestions;
    public int correctAnswers;
    public double score;          // thang 10
    public long durationSec;
    public long completedAt;      // System.currentTimeMillis()
    @NonNull public String questionIds = "";  // "3,7,1"
    @NonNull public String answers = "";      // "0,2,-1"

    public QuizResult() { }

    @Ignore
    public QuizResult(@NonNull String topic, int total, int correct, double score,
                      long durationSec, long completedAt, long[] ids, int[] answers) {
        this.topic = topic;
        this.totalQuestions = total;
        this.correctAnswers = correct;
        this.score = score;
        this.durationSec = durationSec;
        this.completedAt = completedAt;
        this.questionIds = joinLongs(ids);
        this.answers = joinInts(answers);
    }

    // ---- tiện ích chuyển mảng <-> chuỗi ----
    public static String joinLongs(long[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(arr[i]);
        }
        return sb.toString();
    }

    public static String joinInts(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(arr[i]);
        }
        return sb.toString();
    }

    public static long[] parseLongs(String s) {
        if (s == null || s.isEmpty()) return new long[0];
        String[] parts = s.split(",");
        long[] out = new long[parts.length];
        for (int i = 0; i < parts.length; i++) out[i] = Long.parseLong(parts[i].trim());
        return out;
    }

    public static int[] parseInts(String s) {
        if (s == null || s.isEmpty()) return new int[0];
        String[] parts = s.split(",");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) out[i] = Integer.parseInt(parts[i].trim());
        return out;
    }

    // ---- getter/setter (đóng gói: field private, truy cập qua getter/setter) ----
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    @NonNull public String getTopic() { return topic; }
    public void setTopic(@NonNull String topic) { this.topic = topic; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public long getDurationSec() { return durationSec; }
    public void setDurationSec(long durationSec) { this.durationSec = durationSec; }
    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
    @NonNull public String getQuestionIds() { return questionIds; }
    public void setQuestionIds(@NonNull String questionIds) { this.questionIds = questionIds; }
    @NonNull public String getAnswers() { return answers; }
    public void setAnswers(@NonNull String answers) { this.answers = answers; }
    @NonNull public String getExamId() { return examId; }
    public void setExamId(@NonNull String examId) { this.examId = examId; }
    public String getEssayAnswers() { return essayAnswers; }
    public void setEssayAnswers(String essayAnswers) { this.essayAnswers = essayAnswers; }
    @NonNull public String examId = "";        // "" = luyện nhanh, khác rỗng = mã đề thi
    public String essayAnswers;                // bài tự luận, ngăn cách bằng \u001E
}