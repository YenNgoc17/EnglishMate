package com.example.englishmate.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "words")
public class Word {
    @PrimaryKey(autoGenerate = true)
    private long id;
    @NonNull private String word = "";
    private String pronunciation;
    private String partOfSpeech;
    @NonNull private String meaning = "";
    private String example;
    @NonNull private String topic = "";
    private boolean isLearned;
    private boolean isBookmarked;
    private boolean isCustom;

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

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    @NonNull public String getWord() { return word; }
    public void setWord(@NonNull String word) { this.word = word; }
    public String getPronunciation() { return pronunciation; }
    public void setPronunciation(String p) { this.pronunciation = p; }
    public String getPartOfSpeech() { return partOfSpeech; }
    public void setPartOfSpeech(String p) { this.partOfSpeech = p; }
    @NonNull public String getMeaning() { return meaning; }
    public void setMeaning(@NonNull String m) { this.meaning = m; }
    public String getExample() { return example; }
    public void setExample(String e) { this.example = e; }
    @NonNull public String getTopic() { return topic; }
    public void setTopic(@NonNull String t) { this.topic = t; }
    public boolean isLearned() { return isLearned; }
    public void setLearned(boolean v) { this.isLearned = v; }
    public boolean isBookmarked() { return isBookmarked; }
    public void setBookmarked(boolean v) { this.isBookmarked = v; }
    public boolean isCustom() { return isCustom; }
    public void setCustom(boolean v) { this.isCustom = v; }
}