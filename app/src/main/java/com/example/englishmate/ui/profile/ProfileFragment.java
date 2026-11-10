package com.example.englishmate.ui.profile;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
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
import com.google.android.material.button.MaterialButton;import android.content.Intent;
import com.example.englishmate.ui.auth.SettingsActivity;
public class ProfileFragment extends Fragment {
    private TextView tvAvatarLetter, tvProfileName, tvProfileEmail, tvBadgeLevel;
    private Spinner spLevel, spGoal;
    private MaterialButton btnSaveProfile, btnOpenSettings;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private UserProfile currentProfile;
    private final String[] levels = {"A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao"};
    private final String[] goals = {"5 từ / ngày", "10 từ / ngày", "15 từ / ngày", "20 từ / ngày"};
    private final int[] goalValues = {5, 10, 15, 20};
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authManager = AuthManager.getInstance();
        // Ánh xạ View
        tvAvatarLetter = view.findViewById(R.id.tvAvatarLetter);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvBadgeLevel = view.findViewById(R.id.tvBadgeLevel);
        spLevel = view.findViewById(R.id.spLevel);
        spGoal = view.findViewById(R.id.spGoal);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnOpenSettings = view.findViewById(R.id.btnOpenSettings);
        progressBar = view.findViewById(R.id.progressBar);
        // Nạp danh sách vào 2 Spinner
        spLevel.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels));
        spGoal.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, goals));
        // Tải dữ liệu người dùng từ Firestore
        loadUserProfile();
        // Bấm lưu thay đổi
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
        // Bấm mở màn hình Cài đặt (sẽ liên kết ở Bước 6)
        btnOpenSettings.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), SettingsActivity.class);
            startActivity(intent);
        });
    }
    private void loadUserProfile() {
        String uid = authManager.getCurrentUserId();
        if (uid == null) {
            tvProfileEmail.setText(authManager.getCurrentUserEmail());
            return;
        }
        authManager.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!isAdded()) return; // Kiểm tra Fragment vẫn đang hiển thị
                currentProfile = profile;
                tvProfileName.setText(profile.fullName);
                tvProfileEmail.setText(profile.email);
                tvBadgeLevel.setText("Trình độ: " + profile.level);
                // Lấy chữ cái đầu làm Avatar
                if (profile.fullName != null && !profile.fullName.isEmpty()) {
                    tvAvatarLetter.setText(String.valueOf(profile.fullName.toUpperCase().charAt(0)));
                }
                // Chọn đúng mục trong Spinner Trình độ
                for (int i = 0; i < levels.length; i++) {
                    if (levels[i].startsWith(profile.level.substring(0, Math.min(2, profile.level.length())))) {
                        spLevel.setSelection(i);
                        break;
                    }
                }
                // Chọn đúng mục trong Spinner Mục tiêu
                for (int i = 0; i < goalValues.length; i++) {
                    if (goalValues[i] == profile.dailyGoal) {
                        spGoal.setSelection(i);
                        break;
                    }
                }
            }
            @Override
            public void onFailure(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Không thể tải hồ sơ: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveProfileChanges() {
        if (currentProfile == null) return;
        int selectedLevelPos = spLevel.getSelectedItemPosition();
        int selectedGoalPos = spGoal.getSelectedItemPosition();
        currentProfile.level = levels[selectedLevelPos];
        currentProfile.dailyGoal = goalValues[selectedGoalPos];
        progressBar.setVisibility(View.VISIBLE);
        btnSaveProfile.setEnabled(false);
        // Ghi dữ liệu cập nhật lên Firestore
        authManager.updateUserProfile(currentProfile, new AuthManager.AuthCallBack() {
            @Override
            public void onSuccess() {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                tvBadgeLevel.setText("Trình độ: " + currentProfile.level);
                Toast.makeText(requireContext(), "Cập nhật hồ sơ thành công!", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onFailure(String errorMessage) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                btnSaveProfile.setEnabled(true);
                Toast.makeText(requireContext(), "Lỗi khi lưu: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
