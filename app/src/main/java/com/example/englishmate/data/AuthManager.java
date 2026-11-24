package com.example.englishmate.data;

import com.example.englishmate.data.entity.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthManager {
    public interface AuthCallBack {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public interface ProfileCallBack {
        void onSuccess(UserProfile profile);
        void onFailure(String errorMessage);
    }

    private static volatile AuthManager INSTANCE;
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore mFirestore;

    private AuthManager() {
        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();
    }

    public static AuthManager getInstance() {
        if (INSTANCE == null) {
            synchronized (AuthManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AuthManager();
                }
            }
        }
        return INSTANCE;
    }

    // Kiểm tra trạng thái đăng nhập tự động
    public boolean isLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    public String getCurrentUserId() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getCurrentUserEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null && user.getEmail() != null ? user.getEmail() : "";
    }

    // Đăng ký tài khoản và khởi tạo hồ sơ trên Firestore
    public void signUp(String email, String password, String fullName, AuthCallBack callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null) {
                        notifyFailure(callback, task.getException() != null
                                ? task.getException().getMessage()
                                : "Đăng ký thất bại.");
                        return;
                    }

                    FirebaseUser user = task.getResult().getUser();
                    if (user == null) {
                        notifyFailure(callback, "Không lấy được thông tin người dùng.");
                        return;
                    }

                    String uid = user.getUid();
                    UserProfile newProfile = new UserProfile(uid, fullName, email);
                    mFirestore.collection("users").document(uid)
                            .set(newProfile)
                            .addOnSuccessListener(unused -> notifySuccess(callback))
                            .addOnFailureListener(error -> notifyFailure(callback, "Tạo hồ sơ thất bại: " + error.getMessage()));
                });
    }

    // Đăng nhập
    public void signIn(String email, String password, AuthCallBack callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> notifySuccess(callback))
                .addOnFailureListener(error -> notifyFailure(callback, error.getMessage()));
    }

    // Quên mật khẩu
    public void sendPasswordResetEmail(String email, AuthCallBack callback) {
        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(error -> notifyFailure(callback, error.getMessage()));
    }

    // Đăng xuất
    public void signOut() {
        mAuth.signOut();
    }

    // Lấy thông tin hồ sơ từ Firestore
    public void getUserProfile(String uid, ProfileCallBack callback) {
        if (uid == null || uid.trim().isEmpty()) {
            notifyProfileFailure(callback, "UID không hợp lệ.");
            return;
        }

        mFirestore.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        notifyProfileFailure(callback, "Không tìm thấy hồ sơ người dùng.");
                        return;
                    }

                    UserProfile profile = documentSnapshot.toObject(UserProfile.class);
                    if (profile == null) {
                        notifyProfileFailure(callback, "Không thể đọc hồ sơ người dùng.");
                    } else if (callback != null) {
                        callback.onSuccess(profile);
                    }
                })
                .addOnFailureListener(error -> notifyProfileFailure(callback, error.getMessage()));
    }

    // Cập nhật hồ sơ lên Firestore
    public void updateUserProfile(UserProfile profile, AuthCallBack callback) {
        if (profile == null || profile.userId == null || profile.userId.trim().isEmpty()) {
            notifyFailure(callback, "Thông tin người dùng không hợp lệ.");
            return;
        }

        mFirestore.collection("users").document(profile.userId)
                .set(profile)
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(error -> notifyFailure(callback, error.getMessage()));
    }

    private static void notifySuccess(AuthCallBack callback) {
        if (callback != null) {
            callback.onSuccess();
        }
    }

    private static void notifyFailure(AuthCallBack callback, String message) {
        if (callback != null) {
            callback.onFailure(message != null ? message : "Đã xảy ra lỗi.");
        }
    }

    private static void notifyProfileFailure(ProfileCallBack callback, String message) {
        if (callback != null) {
            callback.onFailure(message != null ? message : "Đã xảy ra lỗi.");
        }
    }
}
