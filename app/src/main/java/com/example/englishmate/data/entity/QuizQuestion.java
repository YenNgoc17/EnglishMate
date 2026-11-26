package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Bảng quiz_questions.
 * - Câu trắc nghiệm: qType = "MCQ" (4 đáp án).
 * - Câu tự luận: qType = "ESSAY" (question = đề bài, explanation = bài mẫu, passage = tiêu chí chấm).
 * - examId rỗng = câu hỏi luyện nhanh; examId khác rỗng = thuộc một đề thi có giới hạn thời gian.
 * DB version 3 (xem AppDatabase.MIGRATION_2_3).
 */
@Entity(tableName = "quiz_questions")
public class QuizQuestion {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String topic = "";
    @NonNull public String question = "";
    @NonNull public String optionA = "";
    @NonNull public String optionB = "";
    @NonNull public String optionC = "";
    @NonNull public String optionD = "";
    public int correctIndex;       // 0..3
    public String explanation;

    // ---- Bổ sung cho đề thi (DB v3) ----
    @NonNull public String skill = "";     // VOCAB, GRAMMAR, LISTENING, SPEAKING, READING, WRITING
    @NonNull public String level = "";     // A2, B1, ...
    @NonNull public String qType = "MCQ"; // MCQ | ESSAY
    @NonNull public String examId = "";    // "" = luyện nhanh
    public int examOrder;                  // thứ tự câu trong đề
    public String passage;                 // đoạn đọc / script nghe / tiêu chí chấm bài viết

    public QuizQuestion() { }

    @Ignore
    public QuizQuestion(@NonNull String topic, @NonNull String question,
                        @NonNull String a, @NonNull String b, @NonNull String c, @NonNull String d,
                        int correctIndex, String explanation) {
        this.topic = topic;
        this.question = question;
        this.optionA = a;
        this.optionB = b;
        this.optionC = c;
        this.optionD = d;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.skill = "Ngữ pháp".equals(topic) ? "GRAMMAR" : "VOCAB";
    }

    public String getOption(int i) {
        switch (i) {
            case 0: return optionA;
            case 1: return optionB;
            case 2: return optionC;
            default: return optionD;
        }
    }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    @NonNull public String getTopic() { return topic; }
    public void setTopic(@NonNull String topic) { this.topic = topic; }
    @NonNull public String getQuestion() { return question; }
    public void setQuestion(@NonNull String question) { this.question = question; }
    public void setOptionA(@NonNull String optionA) { this.optionA = optionA; }
    public void setOptionB(@NonNull String optionB) { this.optionB = optionB; }
    public void setOptionC(@NonNull String optionC) { this.optionC = optionC; }
    public void setOptionD(@NonNull String optionD) { this.optionD = optionD; }
    @NonNull public String getOptionA() { return optionA; }
    @NonNull public String getOptionB() { return optionB; }
    @NonNull public String getOptionC() { return optionC; }
    @NonNull public String getOptionD() { return optionD; }
    public int getCorrectIndex() { return correctIndex; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    @NonNull public String getSkill() { return skill; }
    public void setSkill(@NonNull String skill) { this.skill = skill; }
    @NonNull public String getLevel() { return level; }
    public void setLevel(@NonNull String level) { this.level = level; }
    @NonNull public String getQType() { return qType; }
    public void setQType(@NonNull String qType) { this.qType = qType; }
    @NonNull public String getExamId() { return examId; }
    public void setExamId(@NonNull String examId) { this.examId = examId; }
    public int getExamOrder() { return examOrder; }
    public void setExamOrder(int examOrder) { this.examOrder = examOrder; }
    public String getPassage() { return passage; }
    public void setPassage(String passage) { this.passage = passage; }
}