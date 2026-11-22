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
}