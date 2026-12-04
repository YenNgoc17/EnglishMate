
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
import com.example.englishmate.data.sync.FullSyncManager;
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

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(
                        LoginActivity.this, RegisterActivity.class)));

        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(
                        LoginActivity.this, ForgotPasswordActivity.class)));

        btnLogin.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String email = etEmail.getText() != null
                ? etEmail.getText().toString().trim() : "";

        String password = etPassword.getText() != null
                ? etPassword.getText().toString() : "";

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

        authManager.signIn(email, password, new AuthManager.AuthCallBack() {

            @Override
            public void onSuccess() {

                // Kiểm tra Custom Claims Admin và ghi kết quả vào Logcat
                authManager.checkAdminClaim();

                btnLogin.setText("Đang khôi phục dữ liệu học...");

                // Khôi phục dữ liệu học từ Firebase về máy
                FullSyncManager.restoreIfNeeded(
                        LoginActivity.this,
                        (ok, message) -> {

                            setLoading(false);

                            Toast.makeText(
                                    LoginActivity.this,
                                    ok
                                            ? "Đăng nhập thành công!"
                                            : "Đăng nhập thành công. Chưa khôi phục được dữ liệu học, ứng dụng sẽ thử lại sau.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    LoginActivity.this,
                                    MainActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);
                            finish();
                        }
                );
            }

            @Override
            public void onFailure(String errorMessage) {
                setLoading(false);

                String message = errorMessage != null
                        ? errorMessage
                        : "Đăng nhập thất bại, không rõ nguyên nhân.";

                Toast.makeText(
                        LoginActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(
                isLoading ? View.VISIBLE : View.GONE
        );

        btnLogin.setEnabled(!isLoading);

        btnLogin.setText(
                isLoading ? "Đang xác thực..." : "ĐĂNG NHẬP"
        );
    }
}
