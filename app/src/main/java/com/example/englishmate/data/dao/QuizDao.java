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

    // Chỉ lấy câu luyện nhanh (examId rỗng), không lẫn câu của đề thi
    @Query("SELECT * FROM quiz_questions WHERE examId = '' AND (:topic = 'ALL' OR topic = :topic) ORDER BY RANDOM() LIMIT :limit")
    List<QuizQuestion> getRandomQuestions(String topic, int limit);

    // Câu của một đề thi, đúng thứ tự
    @Query("SELECT * FROM quiz_questions WHERE examId = :examId ORDER BY examOrder ASC")
    List<QuizQuestion> getQuestionsByExam(String examId);

    // Danh sách mã đề có sẵn cho một kỹ năng + trình độ
    @Query("SELECT DISTINCT examId FROM quiz_questions WHERE skill = :skill AND level = :level AND examId != '' ORDER BY examId ASC")
    List<String> getExamIds(String skill, String level);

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