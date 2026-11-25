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
 * Room Database - mẫu SINGLETON (một kết nối DB duy nhất trong toàn app).
 *
 * File dùng chung do Yến Ngọc giữ: ai cần thêm bảng/cột thì báo trước để tăng VERSION.
 *
 * VERSION = 2: bản 1 trước đây chỉ có bảng words. Máy đã cài bản cũ sẽ được Room tự xóa
 * và tạo lại DB (fallbackToDestructiveMigration) rồi nạp lại dữ liệu mẫu, nên không bị crash.
 * Lưu ý: từ vựng cá nhân đã thêm trên máy đó sẽ mất. Khi nộp bài nên thay bằng Migration thật
 * nếu muốn giữ dữ liệu.
 */
@Database(
        entities = {Word.class, Lesson.class, QuizQuestion.class, QuizResult.class},
        version = 2,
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
                            .fallbackToDestructiveMigration()
                            .addCallback(seedCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        /** DB mới hoàn toàn (cài lần đầu). */
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            seed();
        }

        /** DB cũ bị xóa và tạo lại do nâng version: onCreate không được gọi nên nạp ở đây. */
        @Override
        public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
            super.onDestructiveMigration(db);
            seed();
        }
    };

    /** Nạp dữ liệu mẫu trong một transaction, chạy ở luồng nền. */
    private static void seed() {
        databaseWriteExecutor.execute(() -> {
            // getInstance() giữ lock lúc build; chờ lock để chắc chắn INSTANCE đã được gán.
            AppDatabase database;
            synchronized (AppDatabase.class) {
                database = INSTANCE;
            }
            if (database == null) return;

            database.runInTransaction(() -> {
                database.wordDao().insertAll(SeedData.words());
                database.lessonDao().insertAll(SeedData.lessons());
                database.quizDao().insertQuestions(SeedData.questions());
            });
        });
    }
}
