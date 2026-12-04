package com.example.englishmate.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.ui.auth.SettingsActivity;
import com.example.englishmate.util.AdminMode;

import java.util.Locale;

/** Tab "Tài khoản" của Admin: thông tin tài khoản, chuyển về chế độ Người học, cài đặt/đăng xuất. */
public class AdminAccountFragment extends Fragment {

    private TextView tvName, tvEmail, tvAvatar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AuthManager auth = AuthManager.getInstance();

        tvName = view.findViewById(R.id.tvAdminAccName);
        tvEmail = view.findViewById(R.id.tvAdminAccEmail);
        tvAvatar = view.findViewById(R.id.tvAdminAvatar);
        tvEmail.setText(auth.getCurrentUserEmail());

        view.findViewById(R.id.btnAccSwitchToUser).setOnClickListener(v ->
                AdminMode.switchToUserMode(requireActivity()));
        view.findViewById(R.id.btnAccSettings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));

        String uid = auth.getCurrentUserId();
        if (uid == null) return;
        auth.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!isAdded() || getView() == null || profile == null) return;
                String name = profile.fullName == null ? "" : profile.fullName.trim();
                if (name.isEmpty()) return;
                tvName.setText(name);
                tvAvatar.setText(name.substring(0, 1).toUpperCase(Locale.getDefault()));
            }

            @Override
            public void onFailure(String errorMessage) { /* giữ giá trị mặc định */ }
        });
    }
}