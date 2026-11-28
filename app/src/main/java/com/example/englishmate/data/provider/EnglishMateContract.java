package com.example.englishmate.data.provider;

import android.net.Uri;

/**
 * "Hợp đồng" của Content Provider: app khác (hoặc chính app này, qua ContentResolver)
 * chỉ cần biết các hằng số ở đây là đọc/ghi được dữ liệu EnglishMate.
 *
 *   content://com.example.englishmate.provider/words              -> toàn bộ từ vựng (CRUD)
 *   content://com.example.englishmate.provider/words/{id}         -> 1 từ
 *   content://com.example.englishmate.provider/words/bookmarked   -> từ đã đánh dấu yêu thích
 *   content://com.example.englishmate.provider/history            -> lịch sử làm bài (chỉ đọc)
 *   content://com.example.englishmate.provider/stats              -> thống kê tiến độ (chỉ đọc)
 *
 * Thêm tham số ?limit=N để giới hạn số dòng trả về.
 */
public final class EnglishMateContract {
    private EnglishMateContract() { }

    public static final String AUTHORITY = "com.example.englishmate.provider";
    public static final Uri BASE_URI = Uri.parse("content://" + AUTHORITY);

    /** Quyền đọc: mức normal (app khác chỉ cần khai báo uses-permission). */
    public static final String PERMISSION_READ = "com.example.englishmate.permission.READ_DATA";
    /** Quyền ghi: mức signature (chỉ app cùng chữ ký mới ghi được). */
    public static final String PERMISSION_WRITE = "com.example.englishmate.permission.WRITE_DATA";

    public static final class Words {
        private Words() { }
        public static final String PATH = "words";
        public static final Uri CONTENT_URI = Uri.withAppendedPath(BASE_URI, PATH);
        public static final Uri BOOKMARKED_URI = Uri.withAppendedPath(CONTENT_URI, "bookmarked");
        public static final String MIME_DIR = "vnd.android.cursor.dir/vnd." + AUTHORITY + ".word";
        public static final String MIME_ITEM = "vnd.android.cursor.item/vnd." + AUTHORITY + ".word";

        public static final String ID = "id";
        public static final String WORD = "word";
        public static final String PRONUNCIATION = "pronunciation";
        public static final String PART_OF_SPEECH = "partOfSpeech";
        public static final String MEANING = "meaning";
        public static final String EXAMPLE = "example";
        public static final String TOPIC = "topic";
        public static final String IS_LEARNED = "isLearned";
        public static final String IS_BOOKMARKED = "isBookmarked";
        public static final String IS_CUSTOM = "isCustom";
    }

    public static final class History {
        private History() { }
        public static final String PATH = "history";
        public static final Uri CONTENT_URI = Uri.withAppendedPath(BASE_URI, PATH);
        public static final String MIME_DIR = "vnd.android.cursor.dir/vnd." + AUTHORITY + ".history";
        public static final String MIME_ITEM = "vnd.android.cursor.item/vnd." + AUTHORITY + ".history";

        public static final String ID = "id";
        public static final String TOPIC = "topic";
        public static final String TOTAL_QUESTIONS = "totalQuestions";
        public static final String CORRECT_ANSWERS = "correctAnswers";
        public static final String SCORE = "score";
        public static final String DURATION_SEC = "durationSec";
        public static final String COMPLETED_AT = "completedAt";
    }

    public static final class Stats {
        private Stats() { }
        public static final String PATH = "stats";
        public static final Uri CONTENT_URI = Uri.withAppendedPath(BASE_URI, PATH);
        public static final String MIME_ITEM = "vnd.android.cursor.item/vnd." + AUTHORITY + ".stats";
    }
}