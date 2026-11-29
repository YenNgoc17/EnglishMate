package com.example.englishmate.ui.auth;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.repository.EnglishRepository;
import com.example.englishmate.data.sync.FullSyncManager;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {
    private AuthManager authManager;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        authManager = AuthManager.getInstance();
        prefs = getSharedPreferences("app_settings", MODE_PRIVATE);

        // Nút back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Nút tự động phát âm & Nhắc nhở
        SwitchMaterial swAutoSpeech = findViewById(R.id.swAutoSpeech);
        swAutoSpeech.setChecked(prefs.getBoolean("auto_speech", true));
        swAutoSpeech.setOnCheckedChangeListener((btn, isChecked) ->
                prefs.edit().putBoolean("auto_speech", isChecked).apply());

        SwitchMaterial swDailyRemind = findViewById(R.id.swDailyRemind);
        swDailyRemind.setEnabled(true);
        swDailyRemind.setChecked(prefs.getBoolean("daily_remind", false));
        swDailyRemind.setOnCheckedChangeListener((btn, isChecked) -> {
                    prefs.edit().putBoolean("daily_remind", isChecked).apply();
                    if (isChecked) {
                        Toast.makeText(this, "Nhắc nhở đã được bật", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Nhắc nhở đã được tắt", Toast.LENGTH_SHORT).show();
                    }
                });


        // Mục Điều khoản & Chính sách
        findViewById(R.id.rowTerms).setOnClickListener(v ->
                startActivity(new Intent(this, TermsActivity.class)));

        // Nút Đăng xuất
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }
    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản này không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> saveThenLogout())
                .show();
    }

    /** Lưu toàn bộ dữ liệu học lên tài khoản trước; chỉ xoá dữ liệu trên máy khi đã lưu xong. */
    private void saveThenLogout() {
        final androidx.appcompat.app.AlertDialog saving = new MaterialAlertDialogBuilder(this)
                .setTitle("Đang lưu dữ liệu học")
                .setMessage("Vui lòng chờ trong giây lát...")
                .setCancelable(false)
                .show();
        FullSyncManager.pushAll(this, true, (ok, message) -> {
            saving.dismiss();
            if (ok) {
                finishLogout();
                return;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Chưa lưu được dữ liệu học")
                    .setMessage("Không thể lưu dữ liệu học lên tài khoản (" + message
                            + "). Nếu vẫn đăng xuất, tiến độ chưa đồng bộ sẽ bị mất.")
                    .setNegativeButton("Ở lại", null)
                    .setPositiveButton("Vẫn đăng xuất", (d, w) -> finishLogout())
                    .show();
        });
    }

    private void finishLogout() {
        FullSyncManager.forgetLocalState(this);   // chặn mọi lần tự gửi trong lúc đang xoá
        EnglishRepository.getInstance(this).clearUserData(() -> {
            authManager.signOut();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

}