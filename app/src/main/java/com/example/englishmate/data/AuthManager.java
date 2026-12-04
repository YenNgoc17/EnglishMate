
package com.example.englishmate.data;

import com.example.englishmate.data.entity.UserProfile;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuthManager {

    public interface AuthCallBack {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public interface ProfileCallBack {
        void onSuccess(UserProfile profile);
        void onFailure(String errorMessage);
    }

    public interface UsersCallBack {
        void onSuccess(List<UserProfile> users);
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

    // Kiểm tra trạng thái đăng nhập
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

    // Đăng ký tài khoản
    public void signUp(String email, String password, String fullName,
                       AuthCallBack callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful() || task.getResult() == null) {
                        notifyFailure(callback,
                                toVietnamese(task.getException(), MODE_SIGNUP));
                        return;
                    }

                    FirebaseUser user = task.getResult().getUser();

                    if (user == null) {
                        notifyFailure(callback,
                                "Không lấy được thông tin người dùng.");
                        return;
                    }

                    String uid = user.getUid();
                    UserProfile newProfile = new UserProfile(uid, fullName, email);

                    mFirestore.collection("users").document(uid)
                            .set(newProfile)
                            .addOnSuccessListener(unused -> notifySuccess(callback))
                            .addOnFailureListener(error -> {
                                user.delete();
                                notifyFailure(callback,
                                        "Tạo hồ sơ thất bại: " + error.getMessage());
                            });
                });
    }

    // Đăng nhập
    public void signIn(String email, String password, AuthCallBack callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> notifySuccess(callback))
                .addOnFailureListener(error ->
                        notifyFailure(callback, toVietnamese(error, MODE_LOGIN)));
    }

    // Quên mật khẩu
    public void sendPasswordResetEmail(String email, AuthCallBack callback) {
        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(error ->
                        notifyFailure(callback, toVietnamese(error, MODE_RESET)));
    }

    // Đăng xuất
    public void signOut() {
        mAuth.signOut();
    }

    // Lấy hồ sơ người dùng
    public void getUserProfile(String uid, ProfileCallBack callback) {
        if (uid == null || uid.trim().isEmpty()) {
            notifyProfileFailure(callback, "UID không hợp lệ.");
            return;
        }

        mFirestore.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        notifyProfileFailure(callback,
                                "Không tìm thấy hồ sơ người dùng.");
                        return;
                    }

                    UserProfile profile =
                            documentSnapshot.toObject(UserProfile.class);

                    if (profile == null) {
                        notifyProfileFailure(callback,
                                "Không thể đọc hồ sơ người dùng.");
                    } else if (callback != null) {
                        callback.onSuccess(profile);
                    }
                })
                .addOnFailureListener(error ->
                        notifyProfileFailure(callback, error.getMessage()));
    }

    // Cập nhật hồ sơ
    public void updateUserProfile(UserProfile profile, AuthCallBack callback) {
        if (profile == null || profile.userId == null
                || profile.userId.trim().isEmpty()) {
            notifyFailure(callback, "Thông tin người dùng không hợp lệ.");
            return;
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("fullName", profile.fullName);
        fields.put("level", profile.level);
        fields.put("dailyGoal", profile.dailyGoal);
        fields.put("avatarUrl",
                profile.avatarUrl != null ? profile.avatarUrl : "");

        mFirestore.collection("users").document(profile.userId)
                .update(fields)
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(error ->
                        notifyFailure(callback, error.getMessage()));
    }

    // Đổi mật khẩu
    public void changePassword(String currentPassword, String newPassword,
                               AuthCallBack callback) {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null || user.getEmail() == null) {
            notifyFailure(callback, "Bạn chưa đăng nhập.");
            return;
        }

        AuthCredential credential =
                EmailAuthProvider.getCredential(user.getEmail(), currentPassword);

        user.reauthenticate(credential)
                .addOnSuccessListener(r ->
                        user.updatePassword(newPassword)
                                .addOnSuccessListener(unused -> notifySuccess(callback))
                                .addOnFailureListener(e ->
                                        notifyFailure(callback,
                                                toVietnamese(e, MODE_PASSWORD))))
                .addOnFailureListener(e ->
                        notifyFailure(callback, toVietnamese(e, MODE_PASSWORD)));
    }

    // Kiểm tra quyền Admin bằng Custom Claims
    public void isCurrentUserAdmin(java.util.function.Consumer<Boolean> callback) {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            if (callback != null) callback.accept(false);
            return;
        }

        user.getIdToken(true)
                .addOnSuccessListener(token -> {
                    Object claim = token.getClaims().get("admin");

                    if (callback != null) {
                        callback.accept(Boolean.TRUE.equals(claim));
                    }
                })
                .addOnFailureListener(error -> {
                    if (callback != null) callback.accept(false);
                });
    }

    // In kết quả Custom Claims ra Logcat để kiểm tra
    public void checkAdminClaim() {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            android.util.Log.d("ADMIN_CHECK", "Chưa đăng nhập");
            return;
        }

        user.getIdToken(true)
                .addOnSuccessListener(token -> {
                    Map<String, Object> claims = token.getClaims();

                    android.util.Log.d("ADMIN_CHECK",
                            "Custom Claims: " + claims);

                    android.util.Log.d("ADMIN_CHECK",
                            "Is Admin: " +
                                    Boolean.TRUE.equals(claims.get("admin")));
                })
                .addOnFailureListener(error ->
                        android.util.Log.e("ADMIN_CHECK",
                                "Không kiểm tra được Claims", error));
    }

    // Lấy danh sách người dùng
    public void getAllUsers(UsersCallBack callback) {
        mFirestore.collection("users").get()
                .addOnSuccessListener(snap -> {
                    List<UserProfile> list = new ArrayList<>();

                    for (DocumentSnapshot d : snap.getDocuments()) {
                        UserProfile p = d.toObject(UserProfile.class);

                        if (p == null) continue;

                        if (p.userId == null || p.userId.isEmpty()) {
                            p.userId = d.getId();
                        }

                        list.add(p);
                    }

                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onFailure(e.getMessage() != null
                                ? e.getMessage() : "Đã xảy ra lỗi.");
                    }
                });
    }

    // Admin cập nhật thông tin người dùng
    public void adminUpdateUser(String uid, String fullName, String level,
                                int dailyGoal, AuthCallBack callback) {
        if (uid == null || uid.trim().isEmpty()) {
            notifyFailure(callback, "UID không hợp lệ.");
            return;
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("fullName", fullName);
        fields.put("level", level);
        fields.put("dailyGoal", dailyGoal);

        mFirestore.collection("users").document(uid).update(fields)
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(e ->
                        notifyFailure(callback, e.getMessage()));
    }

    // Admin xóa dữ liệu hồ sơ và tài liệu tiến độ gốc
    public void adminDeleteUserData(String uid, AuthCallBack callback) {
        if (uid == null || uid.trim().isEmpty()) {
            notifyFailure(callback, "UID không hợp lệ.");
            return;
        }

        WriteBatch batch = mFirestore.batch();

        batch.delete(mFirestore.collection("users").document(uid)
                .collection("progress").document("data"));

        batch.delete(mFirestore.collection("users").document(uid));

        batch.commit()
                .addOnSuccessListener(unused -> notifySuccess(callback))
                .addOnFailureListener(e ->
                        notifyFailure(callback, e.getMessage()));
    }

    private static void notifySuccess(AuthCallBack callback) {
        if (callback != null) callback.onSuccess();
    }

    private static void notifyFailure(AuthCallBack callback, String message) {
        if (callback != null) {
            callback.onFailure(message != null ? message : "Đã xảy ra lỗi.");
        }
    }

    private static final int MODE_LOGIN = 0;
    private static final int MODE_SIGNUP = 1;
    private static final int MODE_RESET = 2;
    private static final int MODE_PASSWORD = 3;

    // Chuyển lỗi Firebase thành tiếng Việt
    private static String toVietnamese(Exception e, int mode) {
        if (e instanceof FirebaseNetworkException) {
            return "Lỗi kết nối mạng, vui lòng kiểm tra Internet!";
        }

        if (e instanceof FirebaseTooManyRequestsException) {
            return "Bạn thử quá nhiều lần, vui lòng đợi một lúc rồi thử lại.";
        }

        if (mode == MODE_SIGNUP) {
            if (e instanceof FirebaseAuthUserCollisionException) {
                return "Email này đã được sử dụng bởi một tài khoản khác!";
            }

            if (e instanceof FirebaseAuthWeakPasswordException) {
                return "Mật khẩu quá yếu, hãy dùng ít nhất 6 ký tự.";
            }
        } else if (mode == MODE_RESET) {
            if (e instanceof FirebaseAuthInvalidUserException) {
                return "Email này chưa được đăng ký trong hệ thống!";
            }
        } else if (mode == MODE_PASSWORD) {
            if (e instanceof FirebaseAuthInvalidCredentialsException
                    || e instanceof FirebaseAuthInvalidUserException) {
                return "Mật khẩu hiện tại không đúng!";
            }

            if (e instanceof FirebaseAuthWeakPasswordException) {
                return "Mật khẩu mới quá yếu, hãy dùng ít nhất 6 ký tự.";
            }
        } else {
            if (e instanceof FirebaseAuthInvalidCredentialsException
                    || e instanceof FirebaseAuthInvalidUserException) {
                return "Sai tài khoản hoặc mật khẩu, vui lòng kiểm tra lại!";
            }
        }

        String m = e != null ? e.getMessage() : null;
        return m != null ? m : "Đã xảy ra lỗi.";
    }

    private static void notifyProfileFailure(ProfileCallBack callback,
                                             String message) {
        if (callback != null) {
            callback.onFailure(message != null ? message : "Đã xảy ra lỗi.");
        }
    }
}
