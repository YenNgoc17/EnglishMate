package com.example.englishmate.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishmate.data.entity.ExamInfo;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.QuizResult;

import java.util.List;


@Dao
public interface QuizDao {
    @Insert
    void insertQuestions(List<QuizQuestion> questions);

    @Insert
    long insertQuestion(QuizQuestion question);

    @Query("SELECT COUNT(*) FROM quiz_questions WHERE question = :question AND examId = :examId")
    int countByQuestionAndExam(String question, String examId);

    // Kiểm tra câu hỏi đã tồn tại trước khi seed dữ liệu bổ sung
    @Query("SELECT COUNT(*) FROM quiz_questions WHERE question = :question")
    int countByQuestion(String question);

    // Chỉ lấy câu luyện nhanh (examId rỗng), không lẫn câu của đề thi
    @Query("SELECT * FROM quiz_questions WHERE examId = '' AND (:topic = 'ALL' OR topic = :topic) ORDER BY RANDOM() LIMIT :limit")
    List<QuizQuestion> getRandomQuestions(String topic, int limit);

    // Đề thi thử TOEIC_* / IELTS_*
    @Query("SELECT COUNT(*) FROM quiz_questions WHERE examId = :examId")
    int countByExam(String examId);

    @Query("SELECT COUNT(DISTINCT examId) FROM quiz_questions WHERE examId LIKE 'TOEIC_%' OR examId LIKE 'IELTS_%'")
    int countExams();

    // Xóa bộ đề cũ (FULL_*) bị lỗi trùng câu từ các phiên bản trước
    @Query("DELETE FROM quiz_questions WHERE examId LIKE 'FULL_%'")
    void deleteLegacyExamQuestions();

    // Thông tin thật của từng đề (số câu, số câu nghe/đọc, số bài viết) để hiển thị trong danh sách đề
    @Query("SELECT examId AS examId, level AS level, COUNT(*) AS total, "
            + "SUM(CASE WHEN qType = 'ESSAY' THEN 1 ELSE 0 END) AS essays, "
            + "SUM(CASE WHEN skill = 'LISTENING' THEN 1 ELSE 0 END) AS listening, "
            + "SUM(CASE WHEN skill = 'READING' THEN 1 ELSE 0 END) AS reading "
            + "FROM quiz_questions WHERE level = :level AND (examId LIKE 'TOEIC_%' OR examId LIKE 'IELTS_%') "
            + "GROUP BY examId ORDER BY examId ASC")
    List<ExamInfo> getExamInfosForLevel(String level);

    // Xóa toàn bộ câu của một đề (dùng khi nạp lại đề có số câu không khớp)
    @Query("DELETE FROM quiz_questions WHERE examId = :examId")
    void deleteExam(String examId);

    // Xóa các đề thi thử không còn trong bộ đề hiện tại
    @Query("DELETE FROM quiz_questions WHERE (examId LIKE 'TOEIC_%' OR examId LIKE 'IELTS_%') AND examId NOT IN (:keepIds)")
    void deleteExamsNotIn(List<String> keepIds);

    // Câu của một đề thi, đúng thứ tự
    @Query("SELECT * FROM quiz_questions WHERE examId = :examId ORDER BY examOrder ASC")
    List<QuizQuestion> getQuestionsByExam(String examId);

    // Danh sách mã đề thi thử có sẵn cho một trình độ
    @Query("SELECT DISTINCT examId FROM quiz_questions WHERE level = :level AND (examId LIKE 'TOEIC_%' OR examId LIKE 'IELTS_%') ORDER BY examId ASC")
    List<String> getExamIdsForLevel(String level);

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

    // ---- Đồng bộ đầy đủ lên Firestore (FullSyncManager) ----
    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC LIMIT :limit")
    List<QuizResult> latestResultsSync(int limit);

    @Query("SELECT COUNT(*) FROM quiz_results WHERE completedAt = :completedAt AND examId = :examId AND topic = :topic")
    int countResult(long completedAt, String examId, String topic);

}