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
    // Kiểm tra đăng nhập
    public boolean isLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    // Lấy ID người dùng hiện tại(UID)
    public String getCurrentUserId() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    // Lấy email người dùng hiện tại
    public String getCurrentUserEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getEmail() : "";
    }

    // Đăng ký tài khoản
    public void signUp(String email, String password, String fullName, AuthCallBack callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(authResult -> {
                    FirebaseUser user = authResult.getResult().getUser();
                    if (user != null) {
                        String uid = user.getUid();
                        UserProfile newProfile = new UserProfile(uid, fullName, email);

                        mFirestore.collection("users").document(uid)
                                .set(newProfile)
                                .addOnSuccessListener(aVoid -> callback.onSuccess())
                                .addOnFailureListener(e -> callback.onFailure("Tạo hồ sơ thất bại: " + e.getMessage()));
                    } else {
                        callback.onFailure("Không lấy được thông tin người dùng.");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // Đăng nhập tài khoản
    public void signIn(String email, String password, AuthCallBack callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // Quên mật khẩu
    public void sendPasswordResetEmail(String email, AuthCallBack callback) {
        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // Đăng xuất
    public void signOut() {
        mAuth.signOut();
    }

    // Lấy thông tin người dùng
    public void getUserProfile(String uid, ProfileCallBack callback) {
        if (uid == null || uid.isEmpty()) {
            callback.onFailure("UID không hợp lệ.");
            return;
        }
        mFirestore.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        UserProfile profile = documentSnapshot.toObject(UserProfile.class);
                        callback.onSuccess(profile);
                    } else {
                        callback.onFailure("Không tìm thấy hồ sơ người dùng.");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // Cập nhật thông tin người dùng
    public void updateUserProfile(UserProfile profile, AuthCallBack callback) {
        if (profile == null || profile.userId == null) {
            callback.onFailure("Thông tin người dùng không hợp lệ.");
            return;
        }
        mFirestore.collection("users").document(profile.userId)
            .set(profile)
            .addOnSuccessListener(aVoid -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }




}
