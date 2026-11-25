package com.example.englishmate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.QuizResult;

import java.util.List;


@Dao
public interface QuizDao {
    @Insert
    void insertQuestions(List<QuizQuestion> questions);

    @Insert
    long insertQuestion(QuizQuestion question);

    @Query("SELECT COUNT(*) FROM quiz_questions WHERE question = :question")
    int countByQuestion(String question);

    @Query("SELECT * FROM quiz_questions WHERE (:topic = 'ALL' OR topic = :topic) ORDER BY RANDOM() LIMIT :limit")
    List<QuizQuestion> getRandomQuestions(String topic, int limit);

    @Query("SELECT * FROM quiz_questions WHERE id IN (:ids)")
    List<QuizQuestion> getQuestionsByIds(List<Long> ids);

    @Insert
    long insertResult(QuizResult result);

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC")
    LiveData<List<QuizResult>> getAllResults();

    @Query("SELECT AVG(score) FROM quiz_results")
    LiveData<Double> averageScore();

    // Dùng khi đăng xuất
    @Query("DELETE FROM quiz_results")
    void deleteAllResults();

}
