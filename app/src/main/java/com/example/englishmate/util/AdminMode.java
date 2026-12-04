package com.example.englishmate.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.englishmate.MainActivity;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.ui.admin.AdminMainActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Quản lý việc chuyển qua lại giữa chế độ Người học và chế độ Admin trên CÙNG một tài khoản.
 *
 * - Quyền Admin chỉ do Firebase Authentication Custom Claim {@code admin=true} quyết định.
 *   Tài khoản không có claim thì không bao giờ vào được chế độ Admin.
 * - Chế độ đang dùng được nhớ theo từng UID để lần mở app sau vào đúng chế độ cũ.
 *   Giá trị nhớ chỉ là tiện ích: mỗi lần vào Admin đều kiểm tra lại claim.
 */
public final class AdminMode {
    private AdminMode() { }

    public static final String MODE_USER = "user";
    public static final String MODE_ADMIN = "admin";

    private static final String FILE = "englishmate_mode";
    private static final String KEY_MODE = "ui_mode_";

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    private static String key() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        return KEY_MODE + (u == null ? "guest" : u.getUid());
    }

    /** Chế độ đã lưu của tài khoản hiện tại (mặc định là Người học). */
    public static String get(Context c) {
        return sp(c).getString(key(), MODE_USER);
    }

    public static void set(Context c, String mode) {
        sp(c).edit().putString(key(), mode).apply();
    }

    /**
     * Dùng sau khi đăng nhập / khi mở app đã đăng nhập: vào đúng chế độ đã dùng lần trước.
     * Nếu lần trước là Admin nhưng bây giờ không còn quyền (hoặc không xác minh được) thì vào chế độ Người học.
     */
    public static void routeToSavedMode(Activity a) {
        AuthManager.getInstance().recordLastLogin();
        if (!MODE_ADMIN.equals(get(a))) {
            openUserHome(a);
            return;
        }
        enterAdminMode(a, false, null);
    }

    /**
     * Kiểm tra claim rồi mở giao diện Admin.
     *
     * @param forceRefresh true để hỏi lại server (nhận claim vừa mới được cấp)
     * @param onDenied     chạy khi không vào được Admin; null thì tự mở giao diện Người học
     */
    public static void enterAdminMode(Activity a, boolean forceRefresh, @Nullable Runnable onDenied) {
        AuthManager.getInstance().checkAdmin(forceRefresh, (isAdmin, verified) -> {
            if (a.isFinishing() || a.isDestroyed()) return;

            if (isAdmin) {
                set(a, MODE_ADMIN);
                startClearTask(a, AdminMainActivity.class);
                return;
            }

            // Chỉ hạ về Người học khi server xác nhận chắc chắn không có quyền;
            // nếu chỉ là mất mạng thì giữ nguyên lựa chọn để lần sau thử lại.
            if (verified) set(a, MODE_USER);

            if (onDenied != null) onDenied.run();
            else openUserHome(a);
        });
    }

    /** Chuyển sang chế độ Người học và nhớ lựa chọn này. */
    public static void switchToUserMode(Activity a) {
        set(a, MODE_USER);
        openUserHome(a);
    }

    /** Mở giao diện Người học (không đổi giá trị đã lưu). */
    public static void openUserHome(Activity a) {
        startClearTask(a, MainActivity.class);
    }

    private static void startClearTask(Activity a, Class<?> target) {
        Intent i = new Intent(a, target);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        a.finish();
    }
}