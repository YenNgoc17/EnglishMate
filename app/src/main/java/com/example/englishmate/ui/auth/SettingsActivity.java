package com.example.englishmate.ui.auth;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
public class SettingsActivity extends AppCompatActivity {
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        authManager = AuthManager.getInstance();
        // Nút back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        // Mục Điều khoản (tạm thời hiển thị Toast)
        findViewById(R.id.rowTerms).setOnClickListener(v ->
                android.widget.Toast.makeText(this, "Điều khoản & Chính sách EnglishMate", android.widget.Toast.LENGTH_SHORT).show()
        );
        // Nút Đăng xuất
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }
    private void confirmLogout() {
        // Hiện hộp thoại xác nhận trước khi đăng xuất
        new MaterialAlertDialogBuilder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản này không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    // Gọi đăng xuất qua AuthManager
                    authManager.signOut();
                    // Chuyển về màn hình Đăng nhập, xóa sạch toàn bộ stack Activity
                    Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

}
