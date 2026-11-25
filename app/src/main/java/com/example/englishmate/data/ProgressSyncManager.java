package com.example.englishmate.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Đồng bộ BẢN TÓM TẮT tiến độ lên Cloud Firestore theo tài khoản:
 *   users/{uid}/progress/summary
 *
 * Phạm vi: chỉ đẩy các con số thống kê (số từ đã thuộc, bài hoàn thành, số lần làm bài, điểm TB)
 * và đọc lại thời điểm đồng bộ gần nhất. KHÔNG khôi phục chi tiết từng từ/bài về Room.
 * Dùng để chứng minh luồng "lưu/đọc dữ liệu trực tuyến theo từng tài khoản".
 *
 * Singleton, cùng kiểu với AuthManager.
 */
public class ProgressSyncManager {

    /** Các con số tiến độ tại một thời điểm. */
    public static class Summary {
        public int wordsLearned, wordsTotal, lessonsDone, lessonsTotal, quizCount;
        public double avgScore;
        public long updatedAt;
    }

    public interface PushCallback {
        void onSuccess(long syncedAt);
        void onFailure(String message);
    }

    public interface PullCallback {
        /** summary = null nếu tài khoản này chưa đồng bộ lần nào. */
        void onResult(Summary summary);
        void onFailure(String message);
    }

    private static volatile ProgressSyncManager INSTANCE;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private ProgressSyncManager() { }

    public static ProgressSyncManager getInstance() {
        if (INSTANCE == null) {
            synchronized (ProgressSyncManager.class) {
                if (INSTANCE == null) INSTANCE = new ProgressSyncManager();
            }
        }
        return INSTANCE;
    }

    private com.google.firebase.firestore.DocumentReference doc() {
        FirebaseUser u = auth.getCurrentUser();
        if (u == null) return null;
        return db.collection("users").document(u.getUid())
                .collection("progress").document("summary");
    }

    public void push(Summary s, PushCallback cb) {
        com.google.firebase.firestore.DocumentReference ref = doc();
        if (ref == null) {
            if (cb != null) cb.onFailure("Chưa đăng nhập.");
            return;
        }
        final long now = System.currentTimeMillis();
        Map<String, Object> m = new HashMap<>();
        m.put("wordsLearned", s.wordsLearned);
        m.put("wordsTotal", s.wordsTotal);
        m.put("lessonsDone", s.lessonsDone);
        m.put("lessonsTotal", s.lessonsTotal);
        m.put("quizCount", s.quizCount);
        m.put("avgScore", s.avgScore);
        m.put("updatedAt", now);
        ref.set(m)
                .addOnSuccessListener(unused -> { if (cb != null) cb.onSuccess(now); })
                .addOnFailureListener(e -> {
                    if (cb != null) cb.onFailure(e.getMessage() != null ? e.getMessage() : "Lỗi không rõ.");
                });
    }

    public void pull(PullCallback cb) {
        com.google.firebase.firestore.DocumentReference ref = doc();
        if (ref == null) {
            if (cb != null) cb.onFailure("Chưa đăng nhập.");
            return;
        }
        ref.get()
                .addOnSuccessListener(snap -> {
                    if (cb == null) return;
                    if (snap == null || !snap.exists()) { cb.onResult(null); return; }
                    cb.onResult(fromSnapshot(snap));
                })
                .addOnFailureListener(e -> {
                    if (cb != null) cb.onFailure(e.getMessage() != null ? e.getMessage() : "Lỗi không rõ.");
                });
    }

    private static Summary fromSnapshot(DocumentSnapshot d) {
        Summary s = new Summary();
        s.wordsLearned = num(d, "wordsLearned");
        s.wordsTotal = num(d, "wordsTotal");
        s.lessonsDone = num(d, "lessonsDone");
        s.lessonsTotal = num(d, "lessonsTotal");
        s.quizCount = num(d, "quizCount");
        Double avg = d.getDouble("avgScore");
        s.avgScore = avg == null ? 0 : avg;
        Long t = d.getLong("updatedAt");
        s.updatedAt = t == null ? 0 : t;
        return s;
    }

    private static int num(DocumentSnapshot d, String key) {
        Long v = d.getLong(key);
        return v == null ? 0 : v.intValue();
    }
}
