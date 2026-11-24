package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** Bảng lessons: bài học ngữ pháp. */
@Entity(tableName = "lessons")
public class Lesson {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String title = "";
    @NonNull public String category = "";
    @NonNull public String level = "";
    public String content;         // công thức + cách dùng
    public String example;
    public String commonMistakes;  // lỗi thường gặp
    public boolean isCompleted;

    public Lesson() { }

    @Ignore
    public Lesson(@NonNull String title, @NonNull String category, @NonNull String level,
                  String content, String example, String commonMistakes) {
        this.title = title;
        this.category = category;
        this.level = level;
        this.content = content;
        this.example = example;
        this.commonMistakes = commonMistakes;
    }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    @NonNull public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }
    @NonNull public String getCategory() { return category; }
    public void setCategory(@NonNull String category) { this.category = category; }
    @NonNull public String getLevel() { return level; }
    public void setLevel(@NonNull String level) { this.level = level; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }
    public String getCommonMistakes() { return commonMistakes; }
    public void setCommonMistakes(String commonMistakes) { this.commonMistakes = commonMistakes; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { this.isCompleted = completed; }

}