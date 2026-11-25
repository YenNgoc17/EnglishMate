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
 * Room Database - mẫu SINGLETON.
 *
 * Bản cập nhật học liệu không thay đổi cấu trúc bảng nên giữ VERSION = 2.
 * Seed bổ sung theo từng mục khi mở DB, không xóa dữ liệu học tập đang có.
 * Nếu thay đổi entity/cột trong các lần sau, cần tăng VERSION và khai báo Migration
 * thay vì dựa vào destructive migration để tránh mất dữ liệu người dùng.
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
        /**
         * Bổ sung học liệu mẫu khi mở DB. Cách seed theo từng mục và kiểm tra trước khi
         * insert giúp bản cập nhật thêm nội dung mà không xóa từ cá nhân/tiến độ cũ.
         */
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            seed();
        }
    };

    /** Seed bổ sung, an toàn khi chạy nhiều lần và không ghi đè tiến độ hiện có. */
    private static void seed() {
        databaseWriteExecutor.execute(() -> {
            AppDatabase database;
            synchronized (AppDatabase.class) {
                database = INSTANCE;
            }
            if (database == null) return;

            database.runInTransaction(() -> {
                for (com.example.englishmate.data.entity.Word word : SeedData.words()) {
                    if (database.wordDao().countByWord(word.getWord()) == 0) {
                        database.wordDao().insert(word);
                    }
                }
                for (com.example.englishmate.data.entity.Lesson lesson : SeedData.lessons()) {
                    if (database.lessonDao().countByTitle(lesson.getTitle()) == 0) {
                        database.lessonDao().insert(lesson);
                    }
                }
                for (com.example.englishmate.data.entity.QuizQuestion question : SeedData.questions()) {
                    if (database.quizDao().countByQuestion(question.getQuestion()) == 0) {
                        database.quizDao().insertQuestion(question);
                    }
                }
            });
        });
    }
}
