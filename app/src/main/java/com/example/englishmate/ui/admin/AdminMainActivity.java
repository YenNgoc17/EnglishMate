package com.example.englishmate.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.ui.auth.LoginActivity;
import com.example.englishmate.util.AdminMode;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.content.Intent;

/**
 * Giao diện dành cho Admin (3 tab: Tổng quan, Người dùng, Tài khoản).
 *
 * Chỉ tài khoản có Custom Claim admin=true mới ở lại được màn này. Mỗi lần mở đều kiểm tra lại claim;
 * nếu không đủ quyền sẽ tự chuyển về giao diện Người học. Phía server vẫn chặn bằng firestore.rules.
 */
public class AdminMainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private View gate;
    private boolean adminVerified = false;   // đã xác minh quyền Admin xong chưa
    private boolean imeVisible = false;      // bàn phím đang hiện

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!AuthManager.getInstance().isLoggedIn()) {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }

        // Tự xử lý toàn bộ inset (thanh hệ thống + bàn phím) để hệ thống không co cửa sổ thêm lần nữa.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_admin_main);

        bottomNav = findViewById(R.id.admin_bottom_nav);
        gate = findViewById(R.id.adminGate);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.admin_main_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
            // Bàn phím hiện: ẩn thanh điều hướng, nội dung dừng ngay trên bàn phím.
            // Bàn phím ẩn: thanh điều hướng tự xử lý inset phía dưới.
            v.setPadding(bars.left, bars.top, bars.right, imeVisible ? ime.bottom : 0);
            updateNavVisibility();
            return insets;
        });

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.nav_admin_dashboard) {
                    bottomNav.setSelectedItemId(R.id.nav_admin_dashboard);
                } else {
                    finish();
                }
            }
        });

        verifyAdminThenShow();
    }

    /** Chưa đủ quyền thì không dựng giao diện Admin. */
    private void verifyAdminThenShow() {
        AuthManager.getInstance().checkAdmin(false, (isAdmin, verified) -> {
            if (isFinishing() || isDestroyed()) return;

            if (!isAdmin) {
                Toast.makeText(this, verified
                                ? "Tài khoản chưa được cấp quyền Admin. Đã chuyển về chế độ Người học."
                                : "Không xác minh được quyền Admin (kiểm tra mạng). Đã chuyển về chế độ Người học.",
                        Toast.LENGTH_LONG).show();
                // Chỉ hạ chế độ đã lưu khi server xác nhận chắc chắn không có quyền.
                if (verified) AdminMode.set(this, AdminMode.MODE_USER);
                AdminMode.openUserHome(this);
                return;
            }

            gate.setVisibility(View.GONE);
            adminVerified = true;
            updateNavVisibility();
            if (getSupportFragmentManager().findFragmentById(R.id.admin_fragment_container) == null) {
                showTab(R.id.nav_admin_dashboard);
            }
        });
    }

    private void updateNavVisibility() {
        if (!adminVerified) bottomNav.setVisibility(View.INVISIBLE);
        else bottomNav.setVisibility(imeVisible ? View.GONE : View.VISIBLE);
    }

    private void showTab(int menuId) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.admin_fragment_container, fragmentFor(menuId))
                .setReorderingAllowed(true)
                .commit();
    }

    /** Các Fragment con gọi hàm này để nhảy sang tab khác (ví dụ "Xem tất cả" người dùng). */
    public void openTab(int menuId) {
        bottomNav.setSelectedItemId(menuId);
    }

    @NonNull
    private Fragment fragmentFor(int menuId) {
        if (menuId == R.id.nav_admin_users) return new AdminUsersFragment();
        if (menuId == R.id.nav_admin_account) return new AdminAccountFragment();
        return new AdminDashboardFragment();
    }
}