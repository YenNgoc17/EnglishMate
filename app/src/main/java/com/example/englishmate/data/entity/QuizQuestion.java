package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** Bảng quiz_questions: câu hỏi trắc nghiệm 4 đáp án. */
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

}