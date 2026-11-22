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
}