package com.example.englishmate.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.englishmate.data.dao.LessonDao;
import com.example.englishmate.data.dao.QuizDao;
import com.example.englishmate.data.dao.WordDao;
import com.example.englishmate.data.entity.Lesson;
import com.example.englishmate.data.entity.QuizQuestion;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.data.entity.Word;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room Database - áp dụng mẫu SINGLETON (chỉ có 1 kết nối DB trong toàn app).
 */
@Database(
        entities = {Word.class, Lesson.class, QuizQuestion.class, QuizResult.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract WordDao wordDao();
    public abstract LessonDao lessonDao();
    public abstract QuizDao quizDao();

    private static volatile AppDatabase INSTANCE;

    /** Luồng nền dùng chung cho mọi thao tác ghi DB (Room không cho chạy trên main thread). */
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(2);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "englishmate.db")
                            .addCallback(seedCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /** Chạy một lần khi DB được tạo lần đầu để nạp dữ liệu mẫu. */
    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                // getInstance() giữ lock trong lúc build; chờ lock để INSTANCE được gán trước khi dùng.
                AppDatabase database;
                synchronized (AppDatabase.class) {
                    database = INSTANCE;
                }
                if (database == null) {
                    return;
                }

                database.runInTransaction(() -> {
                    database.wordDao().insertAll(SeedData.words());
                    database.lessonDao().insertAll(SeedData.lessons());
                    database.quizDao().insertQuestions(SeedData.questions());
                });
            });
        }
    };
}
