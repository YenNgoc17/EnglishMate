package com.example.englishmate.data;
import android.content.Context;
import com.example.englishmate.data.dao.WordDao;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;
public class SyncManager {
    private static SyncManager instance;
    private final FirebaseFirestore firestore;
    private final AuthManager authManager;
    private SyncManager() {
        firestore = FirebaseFirestore.getInstance();
        authManager = AuthManager.getInstance();
    }
    public static synchronized SyncManager getInstance() {
        if (instance == null) {
            instance = new SyncManager();
        }
        return instance;
    }

    public void syncProgressToCloud(Context context, OnSyncCallback callback) {
        String uid = authManager.getCurrentUserId();
        if (uid == null) return;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            WordDao wordDao = AppDatabase.getInstance(context).wordDao();

            Map<String, Object> progressData = new HashMap<>();
            progressData.put("lastSyncTime", System.currentTimeMillis());
            progressData.put("device", android.os.Build.MODEL);
            firestore.collection("users")
                    .document(uid)
                    .collection("learning_progress")
                    .document("summary")
                    .set(progressData, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                        if (callback != null) callback.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onFailure(e.getMessage());
                    });
        });
    }
    public interface OnSyncCallback {
        void onSuccess();
        void onFailure(String error);
    }
}
