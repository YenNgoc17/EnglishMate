package com.example.englishmate.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.example.englishmate.data.AppDatabase;
import com.example.englishmate.data.dao.LessonDao;
import com.example.englishmate.data.dao.QuizDao;
import com.example.englishmate.data.dao.WordDao;
import com.example.englishmate.data.entity.ExamInfo;
import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.data.entity.Word;
import com.example.englishmate.util.LearnPrefs;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Repository: lớp trung gian giữa giao diện (UI) và nguồn dữ liệu (Room).
 * UI chỉ gọi Repository, không biết dữ liệu đến từ đâu. Cũng là SINGLETON.
 * Bản ghép: giữ phần từ vựng của Ngân (có isDuplicate) + thêm phần ngữ pháp, quiz.
 */
public class EnglishRepository {

    public interface Callback<T> { void onResult(T result); }

    private static volatile EnglishRepository INSTANCE;
    private final Context appContext;
    private final WordDao wordDao;
    private final LessonDao lessonDao;
    private final QuizDao quizDao;
    private final ExecutorService executor = AppDatabase.databaseWriteExecutor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private EnglishRepository(Context context) {
        appContext = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);
        wordDao = db.wordDao();
        lessonDao = db.lessonDao();
        quizDao = db.quizDao();
    }

    public static EnglishRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EnglishRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new EnglishRepository(context.getApplicationContext());
                }
            }
        }
        return INSTANCE;
    }

    private void post(Runnable r) { if (r != null) mainHandler.post(r); }

    // =============== WORD (CRUD) ===============
    public LiveData<List<Word>> searchWords(String keyword, String topic, String pos, boolean onlyBookmarked) {
        return wordDao.search(keyword, topic, pos, onlyBookmarked);
    }
    public LiveData<List<Word>> getCustomWords() { return wordDao.observeCustomWords(); }
    public LiveData<Word> getWord(long id) { return wordDao.observeById(id); }

    public void getWordOnce(long id, Callback<Word> cb) {
        executor.execute(() -> { Word w = wordDao.getById(id); mainHandler.post(() -> cb.onResult(w)); });
    }
    public void getRandomWord(Callback<Word> cb) {
        executor.execute(() -> { Word w = wordDao.getRandom(); mainHandler.post(() -> cb.onResult(w)); });
    }
    public void insertWord(Word w, Runnable onDone) {
        executor.execute(() -> { wordDao.insert(w); post(onDone); });
    }
    public void updateWord(Word w, Runnable onDone) {
        executor.execute(() -> { wordDao.update(w); post(onDone); });
    }
    public void deleteWord(Word w, Runnable onDone) {
        executor.execute(() -> { wordDao.delete(w); post(onDone); });
    }
    public void toggleBookmark(long id) { executor.execute(() -> wordDao.toggleBookmark(id)); }
    public void toggleLearned(long id) {
        executor.execute(() -> {
            Word current = wordDao.getByIdSync(id);
            wordDao.toggleLearned(id);
            if (current != null && !current.isLearned()) LearnPrefs.addDailyActivity(appContext);
        });
    }
    public LiveData<Integer> countWords() { return wordDao.countAll(); }
    public LiveData<Integer> countLearnedWords() { return wordDao.countLearned(); }

    /** Kiểm tra trùng từ (không phân biệt hoa thường), bỏ qua từ có id = excludeId. */
    public void isDuplicate(String w, long excludeId, Callback<Boolean> cb) {
        executor.execute(() -> {
            boolean dup = wordDao.countDuplicate(w, excludeId) > 0;
            mainHandler.post(() -> cb.onResult(dup));
        });
    }

    // =============== LESSON ===============
    public LiveData<List<Lesson>> getLessons() { return lessonDao.getAll(); }
    public LiveData<Lesson> getLesson(long id) { return lessonDao.observeById(id); }
    public void toggleLessonCompleted(long id) {
        executor.execute(() -> {
            boolean wasCompleted = lessonDao.isCompleted(id);
            lessonDao.toggleCompleted(id);
            if (!wasCompleted) LearnPrefs.addDailyActivity(appContext);
        });
    }
    public void setLessonCompleted(long id, boolean completed) {
        setLessonCompleted(id, completed, null);
    }
    public void setLessonCompleted(long id, boolean completed, Runnable onDone) {
        executor.execute(() -> {
            // Phương thức này được gọi sau khi người học nộp bài quiz của bài học.
            // saveResult() đã ghi nhận hoạt động quiz, vì vậy không cộng thêm lần nữa
            // khi đánh dấu bài học hoàn thành.
            lessonDao.setCompleted(id, completed);
            post(onDone);
        });
    }
    public LiveData<Integer> countLessons() { return lessonDao.countAll(); }
    public LiveData<Integer> countCompletedLessons() { return lessonDao.countCompleted(); }

    // =============== QUIZ ===============
    public void getRandomQuestions(String topic, int count, Callback<List<QuizQuestion>> cb) {
        executor.execute(() -> {
            List<QuizQuestion> list = quizDao.getRandomQuestions(topic, count);
            mainHandler.post(() -> cb.onResult(list));
        });
    }
    public void getQuestionsByIds(long[] ids, Callback<List<QuizQuestion>> cb) {
        executor.execute(() -> {
            List<Long> idList = new ArrayList<>();
            for (long id : ids) idList.add(id);
            List<QuizQuestion> list = quizDao.getQuestionsByIds(idList);
            mainHandler.post(() -> cb.onResult(list));
        });
    }
    public void getQuestionsByExam(String examId, Callback<List<QuizQuestion>> cb) {
        executor.execute(() -> {
            List<QuizQuestion> list = quizDao.getQuestionsByExam(examId);
            mainHandler.post(() -> cb.onResult(list));
        });
    }
    public void getExamIdsForLevel(String level, Callback<List<String>> cb) {
        executor.execute(() -> {
            List<String> list = quizDao.getExamIdsForLevel(level);
            mainHandler.post(() -> cb.onResult(list));
        });
    }
    public void getExamInfosForLevel(String level, Callback<List<ExamInfo>> cb) {
        executor.execute(() -> {
            List<ExamInfo> list = quizDao.getExamInfosForLevel(level);
            mainHandler.post(() -> cb.onResult(list));
        });
    }
    public void saveResult(QuizResult result, Runnable onDone) {
        executor.execute(() -> { quizDao.insertResult(result); LearnPrefs.addDailyActivity(appContext); post(onDone); });
    }
    public LiveData<List<QuizResult>> getResults() { return quizDao.getAllResults(); }
    public LiveData<Double> getAverageScore() { return quizDao.averageScore(); }

    // =============== ĐĂNG XUẤT ===============
    /** Xóa dữ liệu học cục bộ (từ cá nhân, tiến độ, bookmark, lịch sử quiz)
     *  rồi gọi onDone ở main thread. */
    public void clearUserData(Runnable onDone) {
        executor.execute(() -> {
            wordDao.deleteCustomWords();
            wordDao.resetProgress();
            lessonDao.resetProgress();
            quizDao.deleteAllResults();
            post(onDone);
        });
    }

}