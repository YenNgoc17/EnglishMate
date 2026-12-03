package com.example.englishmate.ui.profile;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.view.WindowManager;
import android.view.WindowInsets;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class EditProfileActivity extends AppCompatActivity {
    private final String[] levels = {"A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao", "C1 - Thành thạo"};
    private final String[] goals = {"5 hoạt động / ngày", "10 hoạt động / ngày", "15 hoạt động / ngày", "20 hoạt động / ngày"};
    private final int[] goalValues = {5, 10, 15, 20};
    private AuthManager auth;
    private UserProfile profile;
    private TextInputLayout tilName, tilCurrent, tilNew, tilConfirm;
    private TextInputEditText etName, etCurrent, etNew, etConfirm;
    private TextView tvEmail, tvAvatarLetter;
    private ImageView imgAvatar;
    private Spinner spLevel, spGoal;
    private MaterialButton btnSave;
    private ScrollView profileScroll;
    private String pendingAvatar;
    private ActivityResultLauncher<String> imagePicker;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        auth = AuthManager.getInstance();
        profileScroll = findViewById(R.id.editProfileScroll);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        tvEmail = findViewById(R.id.tvEditEmail);
        tvAvatarLetter = findViewById(R.id.tvEditAvatarLetter);
        imgAvatar = findViewById(R.id.imgEditAvatar);
        tilName = findViewById(R.id.tilEditName); etName = findViewById(R.id.etEditName);
        tilCurrent = findViewById(R.id.tilCurrentPassword); etCurrent = findViewById(R.id.etCurrentPassword);
        tilNew = findViewById(R.id.tilNewPassword); etNew = findViewById(R.id.etNewPassword);
        tilConfirm = findViewById(R.id.tilConfirmPassword); etConfirm = findViewById(R.id.etConfirmPassword);
        configureKeyboardScrolling();
        spLevel = findViewById(R.id.spEditLevel); spGoal = findViewById(R.id.spEditGoal);
        btnSave = findViewById(R.id.btnSaveEditProfile);
        spLevel.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, levels));
        spGoal.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, goals));
        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::handleAvatar);
        findViewById(R.id.cardEditAvatar).setOnClickListener(v -> imagePicker.launch("image/*"));
        btnSave.setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnUpdatePassword).setOnClickListener(v -> changePassword());
        loadProfile();
    }


    /**
     * Android 15+ chạy edge-to-edge mặc định (targetSdk 37), vì vậy
     * adjustResize đơn thuần không làm vùng nhập co lại. Đọc IME insets,
     * chừa vùng bàn phím và cuộn ô đang focus lên phía trên bàn phím.
     */
    private void configureKeyboardScrolling() {
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            profileScroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                boolean keyboardVisible = insets.isVisible(WindowInsets.Type.ime());
                int bottomInset = Math.max(bars.bottom, ime.bottom);
                view.setPadding(bars.left, bars.top, bars.right, bottomInset + dp(24));
                if (keyboardVisible) {
                    view.post(() -> scrollFocusedFieldAboveKeyboard(ime.bottom));
                }
                return insets;
            });
            profileScroll.requestApplyInsets();
        } else {
            // Android cũ vẫn dùng adjustResize; cuộn lại sau khi layout đổi kích thước.
            profileScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (b < ob) v.post(() -> scrollFocusedFieldAboveKeyboard(0));
            });
        }

        View.OnFocusChangeListener focusListener = (view, hasFocus) -> {
            if (hasFocus) profileScroll.postDelayed(() -> scrollFocusedFieldAboveKeyboard(0), 300);
        };
        etName.setOnFocusChangeListener(focusListener);
        etCurrent.setOnFocusChangeListener(focusListener);
        etNew.setOnFocusChangeListener(focusListener);
        etConfirm.setOnFocusChangeListener(focusListener);
    }

    private void scrollFocusedFieldAboveKeyboard(int imeBottomInset) {
        if (isFinishing() || profileScroll == null) return;
        View focused = getCurrentFocus();
        if (focused == null || focused == profileScroll || focused.getWindowToken() == null) return;
        int[] location = new int[2];
        focused.getLocationOnScreen(location);
        int fieldBottom = location[1] + focused.getHeight();
        int screenHeight = getWindow().getDecorView().getRootView().getHeight();
        int keyboardTop = imeBottomInset > 0 ? screenHeight - imeBottomInset :
                getWindow().getDecorView().getRootView().getHeight();
        int safeBottom = keyboardTop - dp(32);
        int distance = fieldBottom - safeBottom;
        if (distance > 0) profileScroll.smoothScrollBy(0, distance);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void loadProfile() {
        String uid = auth.getCurrentUserId();
        if (uid == null) { finish(); return; }
        auth.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override public void onSuccess(UserProfile p) {
                profile = p;
                etName.setText(p.fullName == null ? "" : p.fullName);
                tvEmail.setText(p.email == null ? auth.getCurrentUserEmail() : p.email);
                tvAvatarLetter.setText(p.fullName == null || p.fullName.isEmpty() ? "U" : p.fullName.substring(0, 1).toUpperCase());
                showAvatar(p.avatarUrl);
                for (int i = 0; i < levels.length; i++) if (p.level != null && levels[i].startsWith(p.level.substring(0, Math.min(2, p.level.length())))) spLevel.setSelection(i);
                for (int i = 0; i < goalValues.length; i++) if (goalValues[i] == p.dailyGoal) spGoal.setSelection(i);
            }
            @Override public void onFailure(String error) { Toast.makeText(EditProfileActivity.this, "Không tải được hồ sơ: " + error, Toast.LENGTH_LONG).show(); }
        });
    }

    private void saveProfile() {
        if (profile == null) return;
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        tilName.setError(null);
        if (name.isEmpty()) { tilName.setError("Vui lòng nhập họ và tên"); return; }
        if (name.length() > 50) { tilName.setError("Họ tên tối đa 50 ký tự"); return; }
        profile.fullName = name;
        profile.level = levels[spLevel.getSelectedItemPosition()];
        profile.dailyGoal = goalValues[spGoal.getSelectedItemPosition()];
        if (pendingAvatar != null) profile.avatarUrl = pendingAvatar;
        btnSave.setEnabled(false);
        auth.updateUserProfile(profile, new AuthManager.AuthCallBack() {
            @Override public void onSuccess() { btnSave.setEnabled(true); Toast.makeText(EditProfileActivity.this, "Đã lưu hồ sơ", Toast.LENGTH_SHORT).show(); finish(); }
            @Override public void onFailure(String error) { btnSave.setEnabled(true); Toast.makeText(EditProfileActivity.this, "Lưu thất bại: " + error, Toast.LENGTH_LONG).show(); }
        });
    }

    private void changePassword() {
        String current = value(etCurrent), next = value(etNew), confirm = value(etConfirm);
        tilCurrent.setError(null); tilNew.setError(null); tilConfirm.setError(null);
        if (current.isEmpty()) { tilCurrent.setError("Nhập mật khẩu hiện tại"); return; }
        if (next.length() < 6) { tilNew.setError("Mật khẩu mới cần ít nhất 6 ký tự"); return; }
        if (!next.equals(confirm)) { tilConfirm.setError("Mật khẩu nhập lại không khớp"); return; }
        findViewById(R.id.btnUpdatePassword).setEnabled(false);
        auth.changePassword(current, next, new AuthManager.AuthCallBack() {
            @Override public void onSuccess() { findViewById(R.id.btnUpdatePassword).setEnabled(true); etCurrent.setText(""); etNew.setText(""); etConfirm.setText(""); Toast.makeText(EditProfileActivity.this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show(); }
            @Override public void onFailure(String error) { findViewById(R.id.btnUpdatePassword).setEnabled(true); tilCurrent.setError(error); }
        });
    }

    private String value(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString(); }

    private void handleAvatar(Uri uri) {
        if (uri == null) return;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) throw new IllegalArgumentException("Ảnh không hợp lệ");
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 160, 160, true);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, out);
            pendingAvatar = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            imgAvatar.setImageBitmap(scaled); imgAvatar.setVisibility(View.VISIBLE); tvAvatarLetter.setVisibility(View.GONE);
        } catch (Exception e) { Toast.makeText(this, "Không thể mở ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
    }

    private void showAvatar(String data) {
        if (data != null && !data.isEmpty()) try {
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            Bitmap b = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (b != null) { imgAvatar.setImageBitmap(b); imgAvatar.setVisibility(View.VISIBLE); tvAvatarLetter.setVisibility(View.GONE); return; }
        } catch (Exception ignored) { }
        imgAvatar.setVisibility(View.GONE); tvAvatarLetter.setVisibility(View.VISIBLE);
    }
}
