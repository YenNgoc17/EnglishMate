package com.example.englishmate.ui.profile;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.ui.ai.AiAgentActivity;
import com.example.englishmate.ui.auth.SettingsActivity;
import com.example.englishmate.util.AdminMode;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {
    private AuthManager authManager;
    private TextView tvName, tvEmail, tvLevel, tvGoal, tvJoined, tvAvatarLetter;
    private ImageView imgAvatar;
    private MaterialButton btnAdmin;
    private View cardAdmin;

    // Chỉ hỏi lại server về claim admin nếu lần hỏi trước đã quá lâu; các lần mở lại tab dùng token sẵn có.
    private static final long ADMIN_REFRESH_INTERVAL_MS = 10 * 60 * 1000L;
    private static long lastAdminRefresh = 0;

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
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvLevel = view.findViewById(R.id.tvProfileLevel);
        tvGoal = view.findViewById(R.id.tvProfileGoal);
        tvJoined = view.findViewById(R.id.tvProfileJoined);
        tvAvatarLetter = view.findViewById(R.id.tvAvatarLetter);
        imgAvatar = view.findViewById(R.id.imgAvatar);
        btnAdmin = view.findViewById(R.id.btnOpenAdmin);
        cardAdmin = view.findViewById(R.id.cardAdminSwitch);

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        view.findViewById(R.id.btnOpenAiAgent).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AiAgentActivity.class)));
        view.findViewById(R.id.btnOpenSettings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));
        // Chuyển sang chế độ Admin: kiểm tra lại claim trên server rồi mới mở giao diện Admin
        btnAdmin.setOnClickListener(v -> {
            btnAdmin.setEnabled(false);
            AdminMode.enterAdminMode(requireActivity(), true, () -> {
                if (!isAdded()) return;
                btnAdmin.setEnabled(true);
                cardAdmin.setVisibility(View.GONE);
                Toast.makeText(requireContext(),
                        "Tài khoản chưa được cấp quyền Admin.", Toast.LENGTH_LONG).show();
            });
        });
        // loadProfile() chạy ở onResume (luôn được gọi ngay sau khi tạo view), không gọi thêm ở đây
    }

    @Override
    public void onResume() {
        super.onResume();
        if (tvName != null) loadProfile();
    }

    private void loadProfile() {
        String uid = authManager.getCurrentUserId();
        if (uid == null) {
            tvName.setText("Chưa đăng nhập");
            tvEmail.setText(authManager.getCurrentUserEmail());
            return;
        }
        authManager.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override public void onSuccess(UserProfile profile) {
                if (!isAdded() || getView() == null || profile == null) return;
                String name = profile.fullName == null || profile.fullName.trim().isEmpty()
                        ? "Người học" : profile.fullName.trim();
                tvName.setText(name);
                tvEmail.setText(profile.email == null ? "" : profile.email);
                tvLevel.setText(profile.level == null || profile.level.trim().isEmpty()
                        ? "Chưa thiết lập" : profile.level);
                tvGoal.setText(profile.dailyGoal + " hoạt động mỗi ngày");
                if (profile.createdAt > 0) {
                    tvJoined.setText("Thành viên từ " + new SimpleDateFormat("MM/yyyy", Locale.getDefault())
                            .format(new Date(profile.createdAt)));
                } else {
                    tvJoined.setText("Thành viên EnglishMate");
                }
                tvAvatarLetter.setText(name.substring(0, 1).toUpperCase(Locale.getDefault()));
                showAvatar(profile.avatarUrl);
                // Không tin trường role trong Firestore để hiển thị quyền quản trị.
                // Chỉ Firebase Authentication Custom Claim admin=true mới được xem là Admin.
                cardAdmin.setVisibility(View.GONE);
                long now = System.currentTimeMillis();
                boolean force = now - lastAdminRefresh > ADMIN_REFRESH_INTERVAL_MS;
                authManager.checkAdmin(force, (isAdmin, verified) -> {
                    if (verified && force) lastAdminRefresh = System.currentTimeMillis();
                    if (isAdded() && cardAdmin != null) {
                        cardAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                    }
                });
            }
            @Override public void onFailure(String errorMessage) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Không thể tải hồ sơ: " + errorMessage,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAvatar(String data) {
        if (data != null && !data.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(data, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bitmap != null) {
                    imgAvatar.setImageBitmap(bitmap);
                    imgAvatar.setVisibility(View.VISIBLE);
                    tvAvatarLetter.setVisibility(View.GONE);
                    return;
                }
            } catch (Exception ignored) { }
        }
        imgAvatar.setVisibility(View.GONE);
        tvAvatarLetter.setVisibility(View.VISIBLE);
    }
}