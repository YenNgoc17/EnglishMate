package com.example.englishmate.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.ui.auth.SettingsActivity;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {
    private TextView tvAvatarLetter, tvProfileName, tvProfileEmail, tvBadgeLevel;
    private Spinner spLevel, spGoal;
    private MaterialButton btnSaveProfile, btnOpenSettings;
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
        spLevel = view.findViewById(R.id.spLevel);
        spGoal = view.findViewById(R.id.spGoal);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnOpenSettings = view.findViewById(R.id.btnOpenSettings);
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
                tvBadgeLevel.setText("Trình độ: " + level);
                tvAvatarLetter.setText(fullName.isEmpty()
                        ? "U" : String.valueOf(fullName.substring(0, 1).toUpperCase()));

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

    private void showProfileError(String message) {
        Toast.makeText(requireContext(), "Không thể tải hồ sơ: " + message,
                Toast.LENGTH_SHORT).show();
    }

    private void saveProfileChanges() {
        if (currentProfile == null) {
            Toast.makeText(requireContext(), "Hồ sơ chưa tải xong.", Toast.LENGTH_SHORT).show();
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
                tvBadgeLevel.setText("Trình độ: " + currentProfile.level);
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
                                Toast.makeText(requireContext(), "Đã cập nhật ảnh đại diện!", Toast.LENGTH_SHORT).show();
                        }
                        @Override
                        public void onFailure(String errorMessage) {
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
                    if (bitmap == null) {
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
