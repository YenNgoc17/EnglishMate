package com.example.englishmate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishmate.data.entity.Lesson;

import java.util.List;

@Dao
public interface LessonDao {
    @Insert
    void insertAll(List<Lesson> lessons);

    @Insert
    long insert(Lesson lesson);

    @Query("SELECT COUNT(*) FROM lessons WHERE title = :title")
    int countByTitle(String title);

    @Query("SELECT * FROM lessons ORDER BY id ASC")
    LiveData<List<Lesson>> getAll();

    @Query("SELECT * FROM lessons WHERE id = :id")
    LiveData<Lesson> observeById(long id);

    @Query("SELECT isCompleted FROM lessons WHERE id = :id")
    boolean isCompleted(long id);

    @Query("UPDATE lessons SET isCompleted = NOT isCompleted WHERE id = :id")
    void toggleCompleted(long id);

    @Query("UPDATE lessons SET isCompleted = :completed WHERE id = :id")
    void setCompleted(long id, boolean completed);

    @Query("SELECT COUNT(*) FROM lessons")
    LiveData<Integer> countAll();

    @Query("SELECT COUNT(*) FROM lessons WHERE isCompleted = 1")
    LiveData<Integer> countCompleted();

    // Dùng khi đăng xuất
    @Query("UPDATE lessons SET isCompleted = 0")
    void resetProgress();

    // ---- Đồng bộ đầy đủ lên Firestore (FullSyncManager) ----
    @Query("SELECT title FROM lessons WHERE isCompleted = 1")
    List<String> completedTitles();

    @Query("UPDATE lessons SET isCompleted = 1 WHERE title IN (:titles)")
    int markCompletedByTitles(List<String> titles);

}