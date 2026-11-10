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
public class RegisterActivity extends AppCompatActivity {
    private TextInputLayout tilFullName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etFullName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private ProgressBar progressBar;
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        // Áp dụng viền an toàn tránh bị thanh điều hướng hệ thống che
        UiUtils.applyInsets(findViewById(R.id.root), true);
        authManager = AuthManager.getInstance();
        // Ánh xạ View
        tilFullName = findViewById(R.id.tilFullName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);
        // Nút quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        // Bấm chuyển sang màn Đăng nhập (khi ấn vào "Đăng nhập")
        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());
        // Xử lý nút Đăng ký
        btnRegister.setOnClickListener(v -> handleRegister());
    }
    private void handleRegister() {
        String fullName = getText(etFullName);
        String email = getText(etEmail);
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);
        // Xóa các lỗi cũ trước khi kiểm tra lại
        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        boolean isValid = true;
        // Kiểm tra Họ và Tên
        if (fullName.isEmpty()) {
            tilFullName.setError("Vui lòng nhập họ và tên của bạn");
            isValid = false;
        }
        // Kiểm tra định dạng Email
        if (email.isEmpty()) {
            tilEmail.setError("Vui lòng nhập địa chỉ email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email không đúng định dạng (vd: abc@gmail.com)");
            isValid = false;
        }
        // Kiểm tra Mật khẩu
        if (password.isEmpty()) {
            tilPassword.setError("Vui lòng nhập mật khẩu");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isValid = false;
        }
        //  Kiểm tra Mật khẩu nhập lại
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Vui lòng xác nhận lại mật khẩu");
            isValid = false;
        } else if (!confirmPassword.equals(password)) {
            tilConfirmPassword.setError("Mật khẩu nhập lại không trùng khớp");
            isValid = false;
        }
        if (!isValid) return;
        // Bật loading và vô hiệu hóa nút bấm để tránh người dùng bấm liên tục
        setLoading(true);
        // Gọi hàm đăng ký qua AuthManager
        authManager.signUp(email, password, fullName, new AuthManager.AuthCallBack() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, "Đăng ký tài khoản thành công!", Toast.LENGTH_SHORT).show();
                // Đăng ký thành công -> Vào thẳng Trang chủ MainActivity
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            @Override
            public void onFailure(String errorMessage) {
                setLoading(false);
                // Dịch các thông báo lỗi Firebase sang tiếng Việt dễ hiểu
                String message = errorMessage;
                if (errorMessage.contains("already in use")) {
                    message = "Email này đã được sử dụng bởi một tài khoản khác!";
                } else if (errorMessage.contains("network error")) {
                    message = "Lỗi kết nối mạng, vui lòng kiểm tra lại Internet!";
                }
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!isLoading);
        btnRegister.setText(isLoading ? "Đang tạo tài khoản..." : "ĐĂNG KÝ NGAY");
    }


}
