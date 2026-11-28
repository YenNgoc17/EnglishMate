package com.example.englishmate.data.provider;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteQueryBuilder;

import com.example.englishmate.data.AppDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Content Provider chia sẻ dữ liệu EnglishMate (đọc thẳng trên cùng file SQLite của Room).
 *
 *  - words   : query / insert / update / delete  (chỉ xoá được từ do người dùng tự thêm)
 *  - history : chỉ query (lịch sử làm bài)
 *  - stats   : chỉ query (thống kê tiến độ)
 *
 * An toàn: cột (projection) và sortOrder đều được kiểm tra whitelist để app khác không
 * chèn được SQL; ghi dữ liệu yêu cầu quyền signature (xem AndroidManifest).
 */
public class EnglishMateProvider extends ContentProvider {

    private static final int WORDS = 1;
    private static final int WORD_ID = 2;
    private static final int WORDS_BOOKMARKED = 3;
    private static final int HISTORY = 4;
    private static final int HISTORY_ID = 5;
    private static final int STATS = 6;

    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        String a = EnglishMateContract.AUTHORITY;
        MATCHER.addURI(a, "words", WORDS);
        MATCHER.addURI(a, "words/bookmarked", WORDS_BOOKMARKED);
        MATCHER.addURI(a, "words/#", WORD_ID);
        MATCHER.addURI(a, "history", HISTORY);
        MATCHER.addURI(a, "history/#", HISTORY_ID);
        MATCHER.addURI(a, "stats", STATS);
    }

    private static final Set<String> WORD_COLUMNS = new HashSet<>(Arrays.asList(
            "id", "word", "pronunciation", "partOfSpeech", "meaning", "example", "topic",
            "isLearned", "isBookmarked", "isCustom"));
    private static final Set<String> HISTORY_COLUMNS = new HashSet<>(Arrays.asList(
            "id", "topic", "totalQuestions", "correctAnswers", "score", "durationSec", "completedAt"));
    /** Cho phép: "cot", "cot ASC", "cot1 DESC, cot2" hoặc RANDOM(). */
    private static final Pattern SORT_OK = Pattern.compile(
            "^(RANDOM\\(\\)|[A-Za-z_]+( (ASC|DESC))?(, ?[A-Za-z_]+( (ASC|DESC))?)*)$");
    private static final Pattern LIMIT_OK = Pattern.compile("^\\d{1,4}$");

    private static final String STATS_SQL =
            "SELECT (SELECT COUNT(*) FROM words) AS wordsTotal, "
                    + "(SELECT COUNT(*) FROM words WHERE isLearned = 1) AS wordsLearned, "
                    + "(SELECT COUNT(*) FROM words WHERE isBookmarked = 1) AS wordsBookmarked, "
                    + "(SELECT COUNT(*) FROM words WHERE isCustom = 1) AS customWords, "
                    + "(SELECT COUNT(*) FROM lessons) AS lessonsTotal, "
                    + "(SELECT COUNT(*) FROM lessons WHERE isCompleted = 1) AS lessonsDone, "
                    + "(SELECT COUNT(*) FROM quiz_results) AS quizCount, "
                    + "(SELECT IFNULL(AVG(score), 0) FROM quiz_results) AS avgScore";

    @Override
    public boolean onCreate() {
        return true; // mở DB lười (lazy) ở lần truy cập đầu tiên
    }

    private SupportSQLiteDatabase db() {
        return AppDatabase.getInstance(requireContextSafe()).getOpenHelper().getWritableDatabase();
    }

    private android.content.Context requireContextSafe() {
        android.content.Context c = getContext();
        if (c == null) throw new IllegalStateException("Provider chưa có Context");
        return c;
    }

    // ------------------------------------------------------------------ query
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        int match = MATCHER.match(uri);
        Cursor cursor;
        switch (match) {
            case WORDS:
            case WORD_ID:
            case WORDS_BOOKMARKED: {
                Where w = new Where(selection, selectionArgs);
                if (match == WORD_ID) w.and("id = ?", String.valueOf(ContentUris.parseId(uri)));
                if (match == WORDS_BOOKMARKED) w.and("isBookmarked = 1");
                cursor = select("words", WORD_COLUMNS, projection, w, sortOrder, uri);
                break;
            }
            case HISTORY:
            case HISTORY_ID: {
                Where w = new Where(selection, selectionArgs);
                if (match == HISTORY_ID) w.and("id = ?", String.valueOf(ContentUris.parseId(uri)));
                cursor = select("quiz_results", HISTORY_COLUMNS, projection, w, sortOrder, uri);
                break;
            }
            case STATS:
                cursor = db().query(new SimpleSQLiteQuery(STATS_SQL));
                break;
            default:
                throw new IllegalArgumentException("URI không hợp lệ: " + uri);
        }
        cursor.setNotificationUri(requireContextSafe().getContentResolver(), uri);
        return cursor;
    }

    private Cursor select(String table, Set<String> allowed, String[] projection, Where w,
                          String sortOrder, Uri uri) {
        String[] cols = projection;
        if (cols == null || cols.length == 0) {
            cols = allowed.toArray(new String[0]);
        } else {
            for (String c : cols) {
                if (!allowed.contains(c)) throw new IllegalArgumentException("Cột không hợp lệ: " + c);
            }
        }
        SupportSQLiteQueryBuilder b = SupportSQLiteQueryBuilder.builder(table).columns(cols);
        if (w.sql.length() > 0) b.selection(w.sql.toString(), w.args.toArray());
        if (sortOrder != null && !sortOrder.isEmpty()) {
            if (!SORT_OK.matcher(sortOrder).matches())
                throw new IllegalArgumentException("sortOrder không hợp lệ");
            b.orderBy(sortOrder);
        }
        String limit = uri.getQueryParameter("limit");
        if (limit != null) {
            if (!LIMIT_OK.matcher(limit).matches()) throw new IllegalArgumentException("limit không hợp lệ");
            b.limit(limit);
        }
        SupportSQLiteQuery q = b.create();
        return db().query(q);
    }

    // ------------------------------------------------------------------ insert
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (MATCHER.match(uri) != WORDS) {
            throw new UnsupportedOperationException("Không hỗ trợ insert vào: " + uri);
        }
        if (values == null) throw new IllegalArgumentException("Thiếu dữ liệu");
        String word = trimOrNull(values.getAsString(EnglishMateContract.Words.WORD));
        String meaning = trimOrNull(values.getAsString(EnglishMateContract.Words.MEANING));
        if (word == null || meaning == null) {
            throw new IllegalArgumentException("Cần có 'word' và 'meaning'");
        }
        SupportSQLiteDatabase db = db();
        try (Cursor c = db.query("SELECT COUNT(*) FROM words WHERE LOWER(word) = LOWER(?)",
                new Object[]{word})) {
            if (c.moveToFirst() && c.getInt(0) > 0) {
                throw new IllegalArgumentException("Từ '" + word + "' đã có trong sổ từ");
            }
        }
        String topic = trimOrNull(values.getAsString(EnglishMateContract.Words.TOPIC));
        ContentValues v = new ContentValues();
        v.put("word", word);
        v.put("meaning", meaning);
        v.put("topic", topic == null ? "Học tập" : topic);
        v.put("pronunciation", trimOrNull(values.getAsString(EnglishMateContract.Words.PRONUNCIATION)));
        v.put("partOfSpeech", trimOrNull(values.getAsString(EnglishMateContract.Words.PART_OF_SPEECH)));
        v.put("example", trimOrNull(values.getAsString(EnglishMateContract.Words.EXAMPLE)));
        v.put("isLearned", 0);
        v.put("isBookmarked", 0);
        v.put("isCustom", 1); // từ do người dùng/agent thêm -> sửa, xoá được trong "Từ của tôi"
        long id = db.insert("words", SQLiteDatabase.CONFLICT_ABORT, v);
        if (id < 0) return null;
        afterWrite(uri);
        return ContentUris.withAppendedId(EnglishMateContract.Words.CONTENT_URI, id);
    }

    // ------------------------------------------------------------------ update
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        int match = MATCHER.match(uri);
        if (match != WORDS && match != WORD_ID) {
            throw new UnsupportedOperationException("Không hỗ trợ update: " + uri);
        }
        if (values == null) throw new IllegalArgumentException("Thiếu dữ liệu");
        ContentValues v = new ContentValues();
        copyText(values, v, EnglishMateContract.Words.MEANING);
        copyText(values, v, EnglishMateContract.Words.EXAMPLE);
        copyText(values, v, EnglishMateContract.Words.TOPIC);
        copyText(values, v, EnglishMateContract.Words.PRONUNCIATION);
        copyText(values, v, EnglishMateContract.Words.PART_OF_SPEECH);
        copyFlag(values, v, EnglishMateContract.Words.IS_LEARNED);
        copyFlag(values, v, EnglishMateContract.Words.IS_BOOKMARKED);
        if (v.size() == 0) throw new IllegalArgumentException("Không có cột nào được phép cập nhật");

        Where w = new Where(selection, selectionArgs);
        if (match == WORD_ID) w.and("id = ?", String.valueOf(ContentUris.parseId(uri)));
        int n = db().update("words", SQLiteDatabase.CONFLICT_ABORT, v,
                w.sql.length() == 0 ? null : w.sql.toString(), w.args.toArray(new String[0]));
        if (n > 0) afterWrite(uri);
        return n;
    }

    // ------------------------------------------------------------------ delete
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        int match = MATCHER.match(uri);
        if (match != WORDS && match != WORD_ID) {
            throw new UnsupportedOperationException("Không hỗ trợ delete: " + uri);
        }
        Where w = new Where(selection, selectionArgs);
        w.and("isCustom = 1"); // không cho xoá kho từ vựng gốc
        if (match == WORD_ID) w.and("id = ?", String.valueOf(ContentUris.parseId(uri)));
        int n = db().delete("words", w.sql.toString(), w.args.toArray(new String[0]));
        if (n > 0) afterWrite(uri);
        return n;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (MATCHER.match(uri)) {
            case WORDS:
            case WORDS_BOOKMARKED: return EnglishMateContract.Words.MIME_DIR;
            case WORD_ID: return EnglishMateContract.Words.MIME_ITEM;
            case HISTORY: return EnglishMateContract.History.MIME_DIR;
            case HISTORY_ID: return EnglishMateContract.History.MIME_ITEM;
            case STATS: return EnglishMateContract.Stats.MIME_ITEM;
            default: return null;
        }
    }

    // ------------------------------------------------------------------ helpers
    /** Báo cho cursor/LiveData đang quan sát biết dữ liệu đổi (Room không tự biết ghi từ provider). */
    private void afterWrite(Uri uri) {
        android.content.Context ctx = requireContextSafe();
        ctx.getContentResolver().notifyChange(uri, null);
        ctx.getContentResolver().notifyChange(EnglishMateContract.Words.CONTENT_URI, null);
        ctx.getContentResolver().notifyChange(EnglishMateContract.Words.BOOKMARKED_URI, null);
        ctx.getContentResolver().notifyChange(EnglishMateContract.Stats.CONTENT_URI, null);
        AppDatabase.getInstance(ctx).getInvalidationTracker().refreshVersionsAsync();
    }

    private static void copyText(ContentValues from, ContentValues to, String key) {
        if (from.containsKey(key)) {
            String s = trimOrNull(from.getAsString(key));
            // meaning / topic là NOT NULL trong schema -> không cho đặt rỗng
            if (s == null && (key.equals(EnglishMateContract.Words.MEANING)
                    || key.equals(EnglishMateContract.Words.TOPIC))) return;
            to.put(key, s);
        }
    }

    private static void copyFlag(ContentValues from, ContentValues to, String key) {
        if (from.containsKey(key)) {
            Boolean b = from.getAsBoolean(key);
            if (b != null) to.put(key, b ? 1 : 0);
        }
    }

    @Nullable
    private static String trimOrNull(@Nullable String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    /** Ghép điều kiện WHERE của người gọi với điều kiện bắt buộc của provider. */
    private static final class Where {
        final StringBuilder sql = new StringBuilder();
        final List<String> args = new ArrayList<>();

        Where(@Nullable String selection, @Nullable String[] selectionArgs) {
            if (selection != null && !selection.trim().isEmpty()) {
                sql.append('(').append(selection).append(')');
                if (selectionArgs != null) args.addAll(Arrays.asList(selectionArgs));
            }
        }

        void and(String clause, String... a) {
            if (sql.length() > 0) sql.append(" AND ");
            sql.append(clause);
            args.addAll(Arrays.asList(a));
        }
    }
}