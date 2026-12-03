package com.example.englishmate.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.ui.admin.AdminUsersActivity;
import com.example.englishmate.ui.auth.SettingsActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileFragment extends Fragment {
    private TextView tvAvatarLetter, tvProfileName, tvProfileEmail, tvBadgeLevel;
    private Spinner spLevel, spGoal;
    private TextInputLayout tilFullName;
    private TextInputEditText etFullName;
    private MaterialButton btnSaveProfile, btnOpenSettings, btnChangePassword, btnOpenAdmin;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private UserProfile currentProfile;

    private final String[] levels = {"A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao", "C1 - Thành thạo"};
    private final String[] goals = {"5 hoạt động / ngày", "10 hoạt động / ngày", "15 hoạt động / ngày", "20 hoạt động / ngày"};
    private final int[] goalValues = {5, 10, 15, 20};
    private ImageView imgAvatar;
    private androidx.activity.result.ActivityResultLauncher<String> pickImageLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authManager = AuthManager.getInstance();

        tvAvatarLetter = view.findViewById(R.id.tvAvatarLetter);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvBadgeLevel = view.findViewById(R.id.tvBadgeLevel);
        tilFullName = view.findViewById(R.id.tilFullName);
        etFullName = view.findViewById(R.id.etFullName);
        spLevel = view.findViewById(R.id.spLevel);
        spGoal = view.findViewById(R.id.spGoal);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnOpenSettings = view.findViewById(R.id.btnOpenSettings);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        btnOpenAdmin = view.findViewById(R.id.btnOpenAdmin);
        progressBar = view.findViewById(R.id.progressBar);
        imgAvatar = view.findViewById(R.id.imgAvatar);

        pickImageLauncher = registerForActivityResult(
                new androidx.activity.result.contract.ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveAvatarImageLocally(uri);
                    }
                }
        );

        view.findViewById(R.id.cardAvatar).setOnClickListener(v ->
                pickImageLauncher.launch("image/*"));

        spLevel.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, levels));
        spGoal.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, goals));

        loadUserProfile();
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnOpenAdmin.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AdminUsersActivity.class)));
        btnOpenSettings.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));
        view.findViewById(R.id.btnOpenAiTutor).setOnClickListener(v ->
                startActivity(new Intent(requireContext(),
                        com.example.englishmate.ui.ai.AiTutorActivity.class)));
    }

    private void loadUserProfile() {
        String uid = authManager.getCurrentUserId();
        if (uid == null) {
            tvProfileName.setText("Chưa đăng nhập");
            tvProfileEmail.setText(authManager.getCurrentUserEmail());
            return;
        }

        authManager.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!isAdded() || getView() == null) return;
                if (profile == null) {
                    showProfileError("Hồ sơ người dùng không hợp lệ.");
                    return;
                }

                currentProfile = profile;
                String fullName = profile.fullName != null ? profile.fullName.trim() : "";
                String level = profile.level != null && !profile.level.trim().isEmpty()
                        ? profile.level.trim() : "A1 - Mới bắt đầu";

                tvProfileName.setText(fullName.isEmpty() ? "Người học" : fullName);
                tvProfileEmail.setText(profile.email != null ? profile.email : "");
                tvBadgeLevel.setText(buildBadge(level));
                tvAvatarLetter.setText(fullName.isEmpty()
                        ? "U" : String.valueOf(fullName.substring(0, 1).toUpperCase()));
                etFullName.setText(fullName);

                // Chỉ admin mới thấy nút quản trị (server vẫn kiểm tra lại bằng firestore.rules)
                btnOpenAdmin.setVisibility(profile.hasAdminRole() ? View.VISIBLE : View.GONE);

                displayAvatar(profile.avatarUrl);

                int levelPrefixLength = Math.min(2, level.length());
                for (int i = 0; i < levels.length; i++) {
                    if (levels[i].startsWith(level.substring(0, levelPrefixLength))) {
                        spLevel.setSelection(i);
                        break;
                    }
                }
                for (int i = 0; i < goalValues.length; i++) {
                    if (goalValues[i] == profile.dailyGoal) {
                        spGoal.setSelection(i);
                        break;
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (!isAdded() || getView() == null) return;
                showProfileError(errorMessage != null ? errorMessage : "Không rõ nguyên nhân.");
            }
        });
    }

    private String buildBadge(String level) {
        String s = "Trình độ: " + level;
        if (currentProfile != null && currentProfile.hasAdminRole()) s += "  •  ADMIN";
        return s;
    }

    private void showProfileError(String message) {
        Toast.makeText(requireContext(), "Không thể tải hồ sơ: " + message,
                Toast.LENGTH_SHORT).show();
    }

    private void saveProfileChanges() {
        if (currentProfile == null) {
            Toast.makeText(requireContext(), "Hồ sơ chưa tải xong.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Họ tên: bắt buộc, tối đa 50 ký tự
        String newName = etFullName.getText() == null ? "" : etFullName.getText().toString().trim();
        tilFullName.setError(null);
        if (newName.isEmpty()) {
            tilFullName.setError("Vui lòng nhập họ và tên");
            return;
        }
        if (newName.length() > 50) {
            tilFullName.setError("Họ tên tối đa 50 ký tự");
            return;
        }

        int levelPosition = spLevel.getSelectedItemPosition();
        int goalPosition = spGoal.getSelectedItemPosition();
        if (levelPosition < 0 || levelPosition >= levels.length
                || goalPosition < 0 || goalPosition >= goalValues.length) {
            Toast.makeText(requireContext(), "Vui lòng chọn trình độ và mục tiêu hợp lệ.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        currentProfile.fullName = newName;
        currentProfile.level = levels[levelPosition];
        currentProfile.dailyGoal = goalValues[goalPosition];
        progressBar.setVisibility(View.VISIBLE);
        btnSaveProfile.setEnabled(false);

        authManager.updateUserProfile(currentProfile, new AuthManager.AuthCallBack() {
            @Override
            public void onSuccess() {
                if (!isAdded() || getView() == null) return;
                progressBar.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                tvBadgeLevel.setText(buildBadge(currentProfile.level));
                tvProfileName.setText(currentProfile.fullName);
                tvAvatarLetter.setText(currentProfile.fullName.substring(0, 1).toUpperCase());
                Toast.makeText(requireContext(), "Cập nhật hồ sơ thành công!",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String errorMessage) {
                if (!isAdded() || getView() == null) return;
                progressBar.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                Toast.makeText(requireContext(), "Lỗi khi lưu: "
                                + (errorMessage != null ? errorMessage : "Không rõ nguyên nhân."),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------------ Đổi mật khẩu
    private TextInputLayout passwordField(Context ctx, String hint, int topMarginPx) {
        TextInputLayout til = new TextInputLayout(ctx);
        til.setHint(hint);
        til.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        til.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMarginPx;
        til.setLayoutParams(lp);
        return til;
    }

    private static String textOf(TextInputLayout til) {
        return til.getEditText() == null || til.getEditText().getText() == null
                ? "" : til.getEditText().getText().toString();
    }

    private void showChangePasswordDialog() {
        Context ctx = requireContext();
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (20 * d);
        int gap = (int) (12 * d);

        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        TextInputLayout tilOld = passwordField(ctx, "Mật khẩu hiện tại", 0);
        TextInputLayout tilNew = passwordField(ctx, "Mật khẩu mới (ít nhất 6 ký tự)", gap);
        TextInputLayout tilConfirm = passwordField(ctx, "Nhập lại mật khẩu mới", gap);
        box.addView(tilOld);
        box.addView(tilNew);
        box.addView(tilConfirm);

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setTitle("Đổi mật khẩu")
                .setView(box)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đổi mật khẩu", null)   // gán sự kiện bên dưới để lỗi không đóng hộp thoại
                .create();

        dialog.setOnShowListener(di -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String oldPw = textOf(tilOld);
            String newPw = textOf(tilNew);
            String confirm = textOf(tilConfirm);
            tilOld.setError(null);
            tilNew.setError(null);
            tilConfirm.setError(null);

            if (oldPw.isEmpty()) { tilOld.setError("Vui lòng nhập mật khẩu hiện tại"); return; }
            if (newPw.length() < 6) { tilNew.setError("Mật khẩu mới phải có ít nhất 6 ký tự"); return; }
            if (newPw.equals(oldPw)) { tilNew.setError("Mật khẩu mới phải khác mật khẩu cũ"); return; }
            if (!newPw.equals(confirm)) { tilConfirm.setError("Mật khẩu nhập lại không khớp"); return; }

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            authManager.changePassword(oldPw, newPw, new AuthManager.AuthCallBack() {
                @Override
                public void onSuccess() {
                    dialog.dismiss();
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "Đổi mật khẩu thành công!",
                            Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(String errorMessage) {
                    if (!dialog.isShowing()) return;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    tilOld.setError(errorMessage);
                }
            });
        }));
        dialog.show();
    }

    // ------------------------------------------------------------------ Ảnh đại diện
    private void saveAvatarImageLocally(android.net.Uri uri) {
        try {
            java.io.InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            android.graphics.Bitmap originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();
            if (originalBitmap == null) {
                Toast.makeText(requireContext(), "Không thể đọc ảnh.", Toast.LENGTH_SHORT).show();
                return;
            }

            int size = 160;
            android.graphics.Bitmap scaledBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, size, size, true);

            java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();

            String base64Image = android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP);

            imgAvatar.setImageBitmap(scaledBitmap);
            imgAvatar.setVisibility(View.VISIBLE);
            tvAvatarLetter.setVisibility(View.GONE);

            if (currentProfile != null) {
                currentProfile.avatarUrl = base64Image;
                authManager.updateUserProfile(currentProfile, new AuthManager.AuthCallBack() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Đã cập nhật ảnh đại diện!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Lỗi khi lưu ảnh: " + errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Lỗi khi xử lý ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void displayAvatar(String avatarData) {
        if (avatarData != null && !avatarData.isEmpty()) {
            try {
                byte[] decodedString = android.util.Base64.decode(avatarData, android.util.Base64.DEFAULT);
                android.graphics.Bitmap decodedBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                if (decodedBitmap != null) {
                    imgAvatar.setImageBitmap(decodedBitmap);
                    imgAvatar.setVisibility(View.VISIBLE);
                    tvAvatarLetter.setVisibility(View.GONE);
                    return;
                }
            } catch (Exception e) {
                java.io.File file = new java.io.File(avatarData);
                if (file.exists()) {
                    android.graphics.Bitmap bitmap = decodeSampled(file.getAbsolutePath(), 160);
                    if (bitmap != null) {   // (bản cũ ghi nhầm "== null" nên ảnh không bao giờ hiện)
                        imgAvatar.setImageBitmap(bitmap);
                        imgAvatar.setVisibility(View.VISIBLE);
                        tvAvatarLetter.setVisibility(View.GONE);
                        return;
                    }
                }
            }
        }
        imgAvatar.setVisibility(View.GONE);
        tvAvatarLetter.setVisibility(View.VISIBLE);
    }

    // Đọc ảnh đã thu nhỏ để đỡ tốn bộ nhớ
    private android.graphics.Bitmap decodeSampled(String path, int reqSize) {
        android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
        o.inJustDecodeBounds = true;                       // chỉ đọc kích thước
        android.graphics.BitmapFactory.decodeFile(path, o);
        int sample = 1;
        while ((o.outWidth / sample) > reqSize * 2 || (o.outHeight / sample) > reqSize * 2) {
            sample *= 2;
        }
        o.inJustDecodeBounds = false;
        o.inSampleSize = sample;
        return android.graphics.BitmapFactory.decodeFile(path, o);
    }
}