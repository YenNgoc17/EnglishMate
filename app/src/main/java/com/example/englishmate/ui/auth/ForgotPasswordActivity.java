package com.example.englishmate.ui.auth;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
public class ForgotPasswordActivity extends AppCompatActivity {
    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSendReset;
    private ProgressBar progressBar;
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        authManager = AuthManager.getInstance();
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        btnSendReset = findViewById(R.id.btnSendReset);
        progressBar = findViewById(R.id.progressBar);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSendReset.setOnClickListener(v -> handleReset());
    }
    private void handleReset() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        tilEmail.setError(null);
        if (email.isEmpty()) {
            tilEmail.setError("Vui lòng nhập email");
            return;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email không đúng định dạng");
            return;
        }
        setLoading(true);
        // Gọi gửi email qua AuthManager
        authManager.sendPasswordResetEmail(email, new AuthManager.AuthCallBack() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(ForgotPasswordActivity.this,
                        "Đã gửi liên kết đặt lại mật khẩu! Vui lòng kiểm tra email của bạn.",
                        Toast.LENGTH_LONG).show();
                finish(); // Đóng màn hình quay về Đăng nhập
            }
            @Override
            public void onFailure(String errorMessage) {
                setLoading(false);
                String msg = errorMessage;
                if (errorMessage.contains("user-not-found")) {
                    msg = "Email này chưa được đăng ký trong hệ thống!";
                }
                Toast.makeText(ForgotPasswordActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSendReset.setEnabled(!isLoading);
        btnSendReset.setText(isLoading ? "Đang gửi..." : "GỬI LIÊN KẾT ĐẶT LẠI");
    }
}

