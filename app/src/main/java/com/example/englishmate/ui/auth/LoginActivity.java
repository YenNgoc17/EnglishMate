package com.example.englishmate.ui.auth;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.englishmate.MainActivity;
import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
public class LoginActivity extends AppCompatActivity {
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private ProgressBar progressBar;
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiUtils.applyInsets(findViewById(R.id.root), true);
        authManager = AuthManager.getInstance();
        if (authManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        UiUtils.applyInsets(findViewById(R.id.root), true);


        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        // Bấm "Đăng ký ngay" -> Mở RegisterActivity
        findViewById(R.id.tvGoRegister).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
        // Bấm "Quên mật khẩu?" -> Mở ForgotPasswordActivity
        findViewById(R.id.tvForgotPassword).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
        // Xử lý nút Đăng nhập
        btnLogin.setOnClickListener(v -> handleLogin());
    }
    private void handleLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        tilEmail.setError(null);
        tilPassword.setError(null);
        boolean isValid = true;
        if (email.isEmpty()) {
            tilEmail.setError("Vui lòng nhập email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email không đúng định dạng");
            isValid = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Vui lòng nhập mật khẩu");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isValid = false;
        }
        if (!isValid) return;
        setLoading(true);
        // Gọi đăng nhập qua AuthManager
        authManager.signIn(email, password, new AuthManager.AuthCallBack() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                // Chuyển vào trang chủ MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            @Override
            public void onFailure(String errorMessage) {
                setLoading(false);
                String msg = "Đăng nhập thất bại: ";
                if (errorMessage.contains("invalid-credential") || errorMessage.contains("wrong-password") || errorMessage.contains("user-not-found")) {
                    msg = "Sai tài khoản hoặc mật khẩu, vui lòng kiểm tra lại!";
                } else if (errorMessage.contains("network error")) {
                    msg = "Lỗi kết nối mạng, vui lòng kiểm tra kết nối Internet!";
                } else {
                    msg += errorMessage;
                }
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!isLoading);
        btnLogin.setText(isLoading ? "Đang xác thực..." : "ĐĂNG NHẬP");
    }

}
