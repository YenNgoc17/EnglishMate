package com.example.englishmate.data.sync;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.example.englishmate.data.AppDatabase;
import com.example.englishmate.data.dao.LessonDao;
import com.example.englishmate.data.dao.QuizDao;
import com.example.englishmate.data.dao.WordDao;
import com.example.englishmate.data.entity.QuizResult;
import com.example.englishmate.data.entity.Word;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Đồng bộ TOÀN BỘ dữ liệu học của tài khoản lên Cloud Firestore và khôi phục lại khi đăng nhập:
 *
 *   users/{uid}/progress/data
 *     learnedWords      : các từ đã thuộc (chữ thường)
 *     bookmarkedWords   : các từ đã đánh dấu yêu thích
 *     completedLessons  : tiêu đề các bài ngữ pháp đã hoàn thành
 *     customWords       : từ do người dùng tự thêm (đủ nội dung để dựng lại)
 *     quizResults       : lịch sử làm bài (kèm đáp án để xem lại)
 *
 * - pushAll(): gửi lên Firestore (gọi trước khi đăng xuất và khi app ra nền).
 * - restoreIfNeeded(): sau khi đăng nhập, kéo dữ liệu về và GỘP vào Room (không ghi đè, không xoá).
 *
 * Bản tóm tắt cũ (ProgressSyncManager, doc "summary") vẫn giữ nguyên để hiển thị thời điểm đồng bộ.
 */
public final class FullSyncManager {
    private FullSyncManager() { }

    /** Kết quả luôn được trả về ở main thread. */
    public interface Callback {
        void onDone(boolean success, @Nullable String message);
    }

    private static final String PREF = "englishmate_sync";
    private static final String KEY_RESTORED_UID = "restored_uid";
    private static final String KEY_LAST_HASH = "last_hash_";
    private static final int MAX_QUIZ_RESULTS = 300;
    private static final int MAX_BYTES_ESTIMATE = 700_000;   // Firestore giới hạn ~1 MiB / tài liệu
    private static final int CHUNK = 400;                    // SQLite giới hạn số tham số của IN (...)
    private static final long TIMEOUT_MS = 12_000;

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean RESTORING = new AtomicBoolean(false);

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    private static DocumentReference doc(String uid) {
        return FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("progress").document("data");
    }

    private static void deliver(@Nullable Callback cb, boolean ok, @Nullable String msg) {
        if (cb == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) cb.onDone(ok, msg);
        else MAIN.post(() -> cb.onDone(ok, msg));
    }

    // ================================================================== PUSH

    /**
     * Gửi toàn bộ dữ liệu học lên tài khoản hiện tại.
     * @param force true = luôn gửi; false = bỏ qua nếu không có gì thay đổi từ lần gửi trước.
     */
    public static void pushAll(Context context, boolean force, @Nullable Callback cb) {
        final Context ctx = context.getApplicationContext();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            deliver(cb, false, "Chưa đăng nhập.");
            return;
        }
        final String uid = user.getUid();
        IO.execute(() -> {
            final Map<String, Object> data;
            try {
                data = buildSnapshot(ctx);
            } catch (Exception e) {
                deliver(cb, false, "Không đọc được dữ liệu học trên máy.");
                return;
            }
            final String hash = String.valueOf(data.hashCode());
            if (!force && hash.equals(prefs(ctx).getString(KEY_LAST_HASH + uid, ""))) {
                deliver(cb, true, null);   // không có thay đổi
                return;
            }
            data.put("updatedAt", System.currentTimeMillis());

            final AtomicBoolean finished = new AtomicBoolean(false);
            final Runnable timeout = () -> {
                if (finished.compareAndSet(false, true)) {
                    deliver(cb, false, "hết thời gian chờ, hãy kiểm tra kết nối mạng");
                }
            };
            MAIN.postDelayed(timeout, TIMEOUT_MS);
            doc(uid).set(data)
                    .addOnSuccessListener(unused -> {
                        if (!finished.compareAndSet(false, true)) return;
                        MAIN.removeCallbacks(timeout);
                        prefs(ctx).edit().putString(KEY_LAST_HASH + uid, hash).apply();
                        deliver(cb, true, null);
                    })
                    .addOnFailureListener(e -> {
                        if (!finished.compareAndSet(false, true)) return;
                        MAIN.removeCallbacks(timeout);
                        deliver(cb, false, e.getMessage() != null ? e.getMessage() : "lỗi không rõ");
                    });
        });
    }

    /** Gửi âm thầm (khi app ra nền). Chỉ chạy nếu dữ liệu của tài khoản này đã được khôi phục xong. */
    public static void pushSilently(Context context) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        if (!user.getUid().equals(prefs(context).getString(KEY_RESTORED_UID, ""))) return;
        pushAll(context, false, null);
    }

    private static Map<String, Object> buildSnapshot(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        Map<String, Object> m = new HashMap<>();
        m.put("learnedWords", sorted(db.wordDao().learnedKeys()));
        m.put("bookmarkedWords", sorted(db.wordDao().bookmarkedKeys()));
        m.put("completedLessons", sorted(db.lessonDao().completedTitles()));

        List<Map<String, Object>> custom = new ArrayList<>();
        for (Word w : db.wordDao().customWordsSync()) {
            Map<String, Object> c = new HashMap<>();
            c.put("word", w.getWord());
            c.put("meaning", w.getMeaning());
            c.put("topic", w.getTopic());
            if (w.getPronunciation() != null) c.put("pronunciation", w.getPronunciation());
            if (w.getPartOfSpeech() != null) c.put("partOfSpeech", w.getPartOfSpeech());
            if (w.getExample() != null) c.put("example", w.getExample());
            custom.add(c);
        }
        m.put("customWords", custom);

        List<Map<String, Object>> results = new ArrayList<>();
        int bytes = 0;
        for (QuizResult r : db.quizDao().latestResultsSync(MAX_QUIZ_RESULTS)) {   // mới nhất trước
            Map<String, Object> q = new HashMap<>();
            q.put("topic", r.getTopic());
            q.put("totalQuestions", r.getTotalQuestions());
            q.put("correctAnswers", r.getCorrectAnswers());
            q.put("score", r.getScore());
            q.put("durationSec", r.getDurationSec());
            q.put("completedAt", r.getCompletedAt());
            q.put("questionIds", r.getQuestionIds());
            q.put("answers", r.getAnswers());
            q.put("examId", r.getExamId());
            if (r.getEssayAnswers() != null) q.put("essayAnswers", r.getEssayAnswers());
            bytes += 200 + r.getTopic().length() + r.getQuestionIds().length() + r.getAnswers().length()
                    + (r.getEssayAnswers() == null ? 0 : r.getEssayAnswers().length() * 3);
            if (bytes > MAX_BYTES_ESTIMATE) break;   // bỏ bớt các lần làm bài cũ nhất
            results.add(q);
        }
        m.put("quizResults", results);
        return m;
    }

    private static List<String> sorted(List<String> in) {
        List<String> out = new ArrayList<>(in);
        Collections.sort(out);
        return out;
    }

    // ================================================================== RESTORE

    /**
     * Sau khi đăng nhập: kéo dữ liệu học từ tài khoản về máy (gộp vào Room).
     * Chỉ chạy một lần cho mỗi lần đăng nhập; nếu lỗi mạng thì lần gọi sau sẽ thử lại.
     */
    public static void restoreIfNeeded(Context context, @Nullable Callback cb) {
        final Context ctx = context.getApplicationContext();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            deliver(cb, false, "Chưa đăng nhập.");
            return;
        }
        final String uid = user.getUid();
        if (uid.equals(prefs(ctx).getString(KEY_RESTORED_UID, ""))) {
            deliver(cb, true, null);   // đã khôi phục rồi
            return;
        }
        if (!RESTORING.compareAndSet(false, true)) {
            deliver(cb, false, "đang khôi phục");
            return;
        }

        final AtomicBoolean finished = new AtomicBoolean(false);
        final Runnable timeout = () -> {
            if (finished.compareAndSet(false, true)) {
                RESTORING.set(false);
                deliver(cb, false, "hết thời gian chờ");
            }
        };
        MAIN.postDelayed(timeout, TIMEOUT_MS);

        doc(uid).get()
                .addOnSuccessListener(snap -> {
                    if (!finished.compareAndSet(false, true)) return;
                    MAIN.removeCallbacks(timeout);
                    if (snap == null || !snap.exists()) {   // tài khoản mới / chưa từng đồng bộ
                        markRestored(ctx, uid);
                        RESTORING.set(false);
                        deliver(cb, true, null);
                        return;
                    }
                    final Map<String, Object> data = snap.getData();
                    IO.execute(() -> {
                        try {
                            applySnapshot(ctx, data);
                            markRestored(ctx, uid);
                            deliver(cb, true, null);
                        } catch (Exception e) {
                            deliver(cb, false, "không khôi phục được dữ liệu");
                        } finally {
                            RESTORING.set(false);
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (!finished.compareAndSet(false, true)) return;
                    MAIN.removeCallbacks(timeout);
                    RESTORING.set(false);
                    deliver(cb, false, e.getMessage() != null ? e.getMessage() : "lỗi không rõ");
                });
    }

    private static void markRestored(Context ctx, String uid) {
        prefs(ctx).edit()
                .putString(KEY_RESTORED_UID, uid)
                .remove(KEY_LAST_HASH + uid)   // lần gửi kế tiếp luôn cập nhật
                .apply();
    }

    /** Gộp dữ liệu từ Firestore vào Room: chỉ thêm / đánh dấu, không xoá và không ghi đè. */
    private static void applySnapshot(Context ctx, Map<String, Object> data) throws InterruptedException {
        final AppDatabase db = AppDatabase.getInstance(ctx);
        awaitSeed(db);
        final WordDao wd = db.wordDao();
        final LessonDao ld = db.lessonDao();
        final QuizDao qd = db.quizDao();

        final List<String> learned = strings(data.get("learnedWords"));
        final List<String> bookmarked = strings(data.get("bookmarkedWords"));
        final List<String> lessons = strings(data.get("completedLessons"));
        final List<Map<String, Object>> custom = maps(data.get("customWords"));
        final List<Map<String, Object>> results = maps(data.get("quizResults"));

        db.runInTransaction(() -> {
            // 1) Từ tự thêm: dựng lại trước để bước đánh dấu bên dưới áp dụng được cho chúng
            for (Map<String, Object> c : custom) {
                String word = str(c.get("word"));
                String meaning = str(c.get("meaning"));
                if (word == null || meaning == null || wd.countByWord(word) > 0) continue;
                String topic = str(c.get("topic"));
                wd.insert(new Word(word, str(c.get("pronunciation")), str(c.get("partOfSpeech")),
                        meaning, str(c.get("example")), topic == null ? "Học tập" : topic, true));
            }
            // 2) Từ đã thuộc / yêu thích
            for (int i = 0; i < learned.size(); i += CHUNK) {
                wd.markLearnedByKeys(learned.subList(i, Math.min(i + CHUNK, learned.size())));
            }
            for (int i = 0; i < bookmarked.size(); i += CHUNK) {
                wd.markBookmarkedByKeys(bookmarked.subList(i, Math.min(i + CHUNK, bookmarked.size())));
            }
            // 3) Bài ngữ pháp đã hoàn thành
            for (int i = 0; i < lessons.size(); i += CHUNK) {
                ld.markCompletedByTitles(lessons.subList(i, Math.min(i + CHUNK, lessons.size())));
            }
            // 4) Lịch sử làm bài (bỏ qua bản đã có)
            for (Map<String, Object> q : results) {
                long completedAt = lng(q.get("completedAt"));
                String examId = str(q.get("examId")) == null ? "" : str(q.get("examId"));
                String topic = str(q.get("topic")) == null ? "" : str(q.get("topic"));
                if (qd.countResult(completedAt, examId, topic) > 0) continue;
                QuizResult r = new QuizResult();
                r.topic = topic;
                r.totalQuestions = (int) lng(q.get("totalQuestions"));
                r.correctAnswers = (int) lng(q.get("correctAnswers"));
                r.score = q.get("score") instanceof Number ? ((Number) q.get("score")).doubleValue() : 0;
                r.durationSec = lng(q.get("durationSec"));
                r.completedAt = completedAt;
                r.questionIds = str(q.get("questionIds")) == null ? "" : str(q.get("questionIds"));
                r.answers = str(q.get("answers")) == null ? "" : str(q.get("answers"));
                r.examId = examId;
                r.essayAnswers = str(q.get("essayAnswers"));
                qd.insertResult(r);
            }
        });
    }

    /**
     * Máy mới cài app: Room nạp kho từ vựng ở luồng nền ngay sau khi mở DB. Nếu đánh dấu "đã thuộc"
     * trước khi nạp xong thì không có từ nào để đánh dấu và dữ liệu bị mất. Hai tác vụ chờ nhau dưới
     * đây chỉ chạy được cùng lúc khi cả 2 luồng của databaseWriteExecutor đã rảnh, nghĩa là việc nạp
     * (được đưa vào hàng đợi trước đó) đã xong.
     */
    private static void awaitSeed(AppDatabase db) throws InterruptedException {
        db.getOpenHelper().getWritableDatabase();   // mở DB -> việc nạp dữ liệu đã được xếp hàng
        final CountDownLatch started = new CountDownLatch(2);
        final CountDownLatch finished = new CountDownLatch(2);
        for (int i = 0; i < 2; i++) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                started.countDown();
                try {
                    started.await(30, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                finished.countDown();
            });
        }
        finished.await(30, TimeUnit.SECONDS);
    }

    // ================================================================== ĐĂNG XUẤT

    /** Gọi ngay trước khi xoá dữ liệu cục bộ lúc đăng xuất, để lần đăng nhập sau khôi phục lại. */
    public static void forgetLocalState(Context context) {
        prefs(context).edit().remove(KEY_RESTORED_UID).apply();
    }

    // ================================================================== tiện ích ép kiểu

    private static String str(Object o) {
        if (!(o instanceof String)) return null;
        String s = ((String) o).trim();
        return s.isEmpty() ? null : s;
    }

    private static long lng(Object o) {
        return o instanceof Number ? ((Number) o).longValue() : 0L;
    }

    private static List<String> strings(Object o) {
        List<String> out = new ArrayList<>();
        if (o instanceof List) {
            for (Object e : (List<?>) o) if (e instanceof String) out.add((String) e);
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> maps(Object o) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (o instanceof List) {
            for (Object e : (List<?>) o) if (e instanceof Map) out.add((Map<String, Object>) e);
        }
        return out;
    }
}