package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** Bảng words: từ vựng (có sẵn + do người dùng thêm). */
@Entity(tableName = "words")
public class Word {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String word = "";
    public String pronunciation;
    public String partOfSpeech;
    @NonNull public String meaning = "";
    public String example;
    @NonNull public String topic = "";

    public boolean isLearned;     // đã thuộc
    public boolean isBookmarked;  // yêu thích
    public boolean isCustom;      // do người dùng tự thêm (được sửa/xóa)

    public Word() { }

    @Ignore
    public Word(@NonNull String word, String pronunciation, String partOfSpeech,
                @NonNull String meaning, String example, @NonNull String topic, boolean isCustom) {
        this.word = word;
        this.pronunciation = pronunciation;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
        this.example = example;
        this.topic = topic;
        this.isCustom = isCustom;
    }
}