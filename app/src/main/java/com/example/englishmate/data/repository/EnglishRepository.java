package com.example.englishmate.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.englishmate.data.AppDatabase;
import com.example.englishmate.data.dao.WordDao;
import com.example.englishmate.data.entity.Word;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class EnglishRepository {
    public interface Callback<T> { void onResult(T result); }

    private static volatile EnglishRepository INSTANCE;
    private final WordDao wordDao;
    private final ExecutorService executor = AppDatabase.databaseWriteExecutor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private EnglishRepository(Context context) {
        wordDao = AppDatabase.getInstance(context).wordDao();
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
    public void toggleLearned(long id) { executor.execute(() -> wordDao.toggleLearned(id)); }
    public LiveData<Integer> countWords() { return wordDao.countAll(); }
    public LiveData<Integer> countLearnedWords() { return wordDao.countLearned(); }
    public void isDuplicate(String w, long excludeId, Callback<Boolean> cb) {
        executor.execute(() -> {
            boolean dup = wordDao.countDuplicate(w, excludeId) > 0;
            mainHandler.post(() -> cb.onResult(dup));
        });
    }
}