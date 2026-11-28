package com.example.englishmate.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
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
 * VERSION 3: thêm cột cho đề thi (skill, level, qType, examId, examOrder, passage)
 * và cột examId / essayAnswers cho quiz_results. Dùng Migration thủ công để
 * KHÔNG mất lịch sử học của người dùng (không dùng destructive migration).
 * Seed bổ sung theo từng mục, kiểm tra trùng trước khi insert.
 */
@Database(
        entities = {Word.class, Lesson.class, QuizQuestion.class, QuizResult.class},
        version = 5,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract WordDao wordDao();
    public abstract LessonDao lessonDao();
    public abstract QuizDao quizDao();

    private static volatile AppDatabase INSTANCE;

    /** Luồng nền dùng chung cho mọi thao tác ghi DB (Room không cho chạy trên main thread). */
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(2);

    /** 3 -> 4: không đổi cấu trúc; kích hoạt seed lại kho từ vựng mở rộng cho người đã cài app. */
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Seed được chạy trong callback onOpen sau khi nâng phiên bản.
        }
    };

    /** 4 -> 5: chuyển các từ đã bị gán nhầm topic A1-C1 về chủ đề thực tế. */
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Mặc định đưa các từ từng mang topic là CEFR về Học tập.
            db.execSQL("UPDATE words SET topic = 'Học tập' WHERE topic IN ('A1','A2','B1','B2','C1')");
            db.execSQL("UPDATE words SET topic = 'Giao tiếp' WHERE LOWER(word) IN ('appointment','recommend')");
            db.execSQL("UPDATE words SET topic = 'Du lịch' WHERE LOWER(word) IN ('reservation','traffic')");
            db.execSQL("UPDATE words SET topic = 'Đời sống' WHERE LOWER(word) = 'neighbourhood'");
            db.execSQL("UPDATE words SET topic = 'Công việc' WHERE LOWER(word) IN ('available','achievement','efficient','contribute','reliable','maintain','priority','flexible','negotiate','retain','allocate')");
            db.execSQL("UPDATE words SET topic = 'Ẩm thực' WHERE LOWER(word) = 'traditional'");
        }
    };

    /** 2 -> 3: thêm cột cho đề thi, giữ nguyên dữ liệu cũ. */
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN skill TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN level TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN qType TEXT NOT NULL DEFAULT 'MCQ'");
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN examId TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN examOrder INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE quiz_questions ADD COLUMN passage TEXT");
            // Gán skill cho các câu luyện nhanh đã có
            db.execSQL("UPDATE quiz_questions SET skill = 'VOCAB' WHERE topic = 'Từ vựng'");
            db.execSQL("UPDATE quiz_questions SET skill = 'GRAMMAR' WHERE topic = 'Ngữ pháp'");

            db.execSQL("ALTER TABLE quiz_results ADD COLUMN examId TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE quiz_results ADD COLUMN essayAnswers TEXT");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "englishmate.db")
                            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                            .addCallback(seedCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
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
                // Từ vựng: lấy danh sách từ đã có bằng 1 truy vấn rồi chỉ thêm từ còn thiếu
                java.util.Set<String> have = new java.util.HashSet<>(database.wordDao().allWordKeys());
                for (Word word : SeedDataExtra.words()) {
                    if (have.add(word.getWord().toLowerCase(java.util.Locale.ROOT))) {
                        database.wordDao().insert(word);
                    }
                }
                // Người đã cài app từ trước có sẵn 1.000 từ nhưng chưa có phiên âm -> điền bù.
                // Chỉ chạy khi còn từ thiếu phiên âm nên các lần mở app sau không tốn thêm thời gian.
                if (database.wordDao().countMissingPronunciation() > 0) {
                    for (java.util.Map.Entry<String, String> e : VocabularyExpansion.pronunciations().entrySet()) {
                        database.wordDao().fillPronunciation(e.getKey(), e.getValue());
                    }
                }
                // Sửa loại từ / câu ví dụ đã lưu sai ở các phiên bản trước (chạy đúng một lần)
                if (database.wordDao().hasOutdatedPartOfSpeech() > 0) {
                    for (Word w : VocabularyExpansion.words()) {
                        database.wordDao().fixPartOfSpeech(w.getWord(), w.getPartOfSpeech(), w.getExample());
                    }
                }
                java.util.List<Lesson> lessons = new java.util.ArrayList<>(SeedDataExtra.lessons());
                for (Lesson lesson : lessons) {
                    if (database.lessonDao().countByTitle(lesson.getTitle()) == 0) {
                        database.lessonDao().insert(lesson);
                    }
                }
                // Câu luyện nhanh (không thuộc đề thi)
                for (QuizQuestion question : SeedDataExtra.questions()) {
                    if (database.quizDao().countByQuestion(question.getQuestion()) == 0) {
                        database.quizDao().insertQuestion(question);
                    }
                }
                // Đề thi thử TOEIC / IELTS: xóa bộ đề cũ bị lỗi, rồi đồng bộ với ExamSeed.
                // Đề nào có số câu khác bộ đề hiện tại (đề cũ, hoặc dữ liệu bị nạp trùng/thiếu) sẽ được xóa và nạp lại,
                // đề không còn trong bộ đề thì bị xóa. Không lọc trùng theo nội dung câu vì nhiều đề dùng chung câu.
                database.quizDao().deleteLegacyExamQuestions();
                java.util.Map<String, java.util.List<QuizQuestion>> exams = new java.util.LinkedHashMap<>();
                for (QuizQuestion q : ExamSeed.questions()) {
                    exams.computeIfAbsent(q.getExamId(), k -> new java.util.ArrayList<>()).add(q);
                }
                database.quizDao().deleteExamsNotIn(new java.util.ArrayList<>(exams.keySet()));
                for (java.util.Map.Entry<String, java.util.List<QuizQuestion>> e : exams.entrySet()) {
                    int haveQuestions = database.quizDao().countByExam(e.getKey());
                    if (haveQuestions == e.getValue().size()) continue;
                    if (haveQuestions > 0) database.quizDao().deleteExam(e.getKey());
                    database.quizDao().insertQuestions(e.getValue());
                }
            });
        });
    }
}