package com.example.englishmate.data.entity;

/**
 * Thông tin tổng hợp của một đề thi, đọc thẳng từ bảng quiz_questions (không phải @Entity).
 * Dùng để danh sách đề hiển thị đúng số câu / thời gian thật của đề.
 */
public class ExamInfo {
    public String examId;
    public String level;
    public int total;      // tổng số mục (trắc nghiệm + bài viết)
    public int essays;     // số bài viết
    public int listening;  // số câu nghe
    public int reading;    // số câu đọc

    public int mcq() { return total - essays; }
}