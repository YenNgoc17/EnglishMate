package com.example.englishmate.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.util.AdminMode;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Tab "Tổng quan" của Admin: số liệu người dùng lấy từ collection users. */
public class AdminDashboardFragment extends Fragment {

    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final String[] LEVEL_KEYS = {"A1", "A2", "B1", "B2", "C1"};
    private static final String OTHER = "Khác";
    private static final int RECENT_COUNT = 5;

    private AuthManager authManager;
    private ProgressBar dashProgress;
    private TextView tvDashError, tvAdminHello, tvStatTotal, tvStatNew7, tvStatNew30, tvStatGoal, tvStatActive24, tvStatActive7, tvDashUpdated;
    private View dashContent;
    private LinearLayout levelContainer, recentContainer, loginContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authManager = AuthManager.getInstance();

        dashProgress = view.findViewById(R.id.dashProgress);
        tvDashError = view.findViewById(R.id.tvDashError);
        dashContent = view.findViewById(R.id.dashContent);
        tvAdminHello = view.findViewById(R.id.tvAdminHello);
        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvStatNew7 = view.findViewById(R.id.tvStatNew7);
        tvStatNew30 = view.findViewById(R.id.tvStatNew30);
        tvStatGoal = view.findViewById(R.id.tvStatGoal);
        levelContainer = view.findViewById(R.id.levelContainer);
        recentContainer = view.findViewById(R.id.recentContainer);
        loginContainer = view.findViewById(R.id.loginContainer);
        tvDashUpdated = view.findViewById(R.id.tvDashUpdated);
        tvStatActive24 = view.findViewById(R.id.tvStatActive24);
        tvStatActive7 = view.findViewById(R.id.tvStatActive7);

        ((TextView) view.findViewById(R.id.tvAdminHeroEmail)).setText(authManager.getCurrentUserEmail());

        view.findViewById(R.id.btnSwitchToUser).setOnClickListener(v ->
                AdminMode.switchToUserMode(requireActivity()));
        view.findViewById(R.id.btnDashRefresh).setOnClickListener(v -> loadStats());
        tvDashError.setOnClickListener(v -> loadStats());
        view.findViewById(R.id.btnViewAllUsers).setOnClickListener(v -> {
            if (getActivity() instanceof AdminMainActivity) {
                ((AdminMainActivity) getActivity()).openTab(R.id.nav_admin_users);
            }
        });

        loadAdminName();
        loadStats();
    }

    private boolean alive() {
        return isAdded() && getView() != null;
    }

    private void loadAdminName() {
        String uid = authManager.getCurrentUserId();
        if (uid == null) return;
        authManager.getUserProfile(uid, new AuthManager.ProfileCallBack() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!alive() || profile == null) return;
                if (profile.fullName != null && !profile.fullName.trim().isEmpty()) {
                    tvAdminHello.setText("Xin chào, " + profile.fullName.trim());
                }
            }

            @Override
            public void onFailure(String errorMessage) { /* giữ lời chào mặc định */ }
        });
    }

    private void loadStats() {
        dashProgress.setVisibility(View.VISIBLE);
        tvDashError.setVisibility(View.GONE);
        authManager.getAllUsers(new AuthManager.UsersCallBack() {
            @Override
            public void onSuccess(List<UserProfile> users) {
                if (!alive()) return;
                dashProgress.setVisibility(View.GONE);
                dashContent.setVisibility(View.VISIBLE);
                tvDashUpdated.setText("Cập nhật lúc "
                        + new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
                tvDashUpdated.setVisibility(View.VISIBLE);
                bind(users != null ? users : new ArrayList<>());
            }

            @Override
            public void onFailure(String errorMessage) {
                if (!alive()) return;
                dashProgress.setVisibility(View.GONE);
                tvDashError.setText("Không tải được thống kê: " + errorMessage + "\nChạm để thử lại.");
                tvDashError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void bind(List<UserProfile> users) {
        long now = System.currentTimeMillis();
        int total = users.size();
        int new7 = 0, new30 = 0, goalCount = 0, active24 = 0, active7 = 0;
        long goalSum = 0;

        Map<String, Integer> levels = new LinkedHashMap<>();
        for (String k : LEVEL_KEYS) levels.put(k, 0);
        levels.put(OTHER, 0);

        for (UserProfile u : users) {
            if (u.createdAt > 0) {
                long age = now - u.createdAt;
                if (age <= 7 * DAY_MS) new7++;
                if (age <= 30 * DAY_MS) new30++;
            }
            if (u.lastLoginAt > 0) {
                long since = now - u.lastLoginAt;
                if (since <= DAY_MS) active24++;
                if (since <= 7 * DAY_MS) active7++;
            }
            if (u.dailyGoal > 0) {
                goalSum += u.dailyGoal;
                goalCount++;
            }
            String key = levelKey(u.level);
            levels.put(key, levels.get(key) + 1);
        }

        tvStatTotal.setText(String.valueOf(total));
        tvStatNew7.setText(String.valueOf(new7));
        tvStatNew30.setText(String.valueOf(new30));
        tvStatActive24.setText(String.valueOf(active24));
        tvStatActive7.setText(String.valueOf(active7));
        if (goalCount == 0) {
            tvStatGoal.setText("–");
        } else {
            double avg = (double) goalSum / goalCount;
            tvStatGoal.setText(avg == Math.rint(avg)
                    ? String.valueOf((int) avg)
                    : String.format(Locale.getDefault(), "%.1f", avg));
        }

        bindLevels(levels, total);
        bindRecent(users);
        bindRecentLogins(users);
    }

    /** "A2 - Cơ bản" → "A2". Chuỗi không nhận ra được xếp vào "Khác". */
    private static String levelKey(String level) {
        if (level == null) return OTHER;
        String head = level.trim().toUpperCase(Locale.ROOT);
        for (String k : LEVEL_KEYS) {
            if (head.startsWith(k)) return k;
        }
        return OTHER;
    }

    private void bindLevels(Map<String, Integer> levels, int total) {
        levelContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Map.Entry<String, Integer> e : levels.entrySet()) {
            // Ẩn dòng "Khác" khi không có ai
            if (OTHER.equals(e.getKey()) && e.getValue() == 0) continue;
            View row = inflater.inflate(R.layout.item_admin_level_bar, levelContainer, false);
            ((TextView) row.findViewById(R.id.tvLevelLabel)).setText(e.getKey());
            ((TextView) row.findViewById(R.id.tvLevelCount)).setText(String.valueOf(e.getValue()));
            ProgressBar bar = row.findViewById(R.id.barLevel);
            bar.setMax(Math.max(total, 1));
            bar.setProgress(e.getValue());
            levelContainer.addView(row);
        }
    }

    private void bindRecent(List<UserProfile> users) {
        recentContainer.removeAllViews();
        List<UserProfile> sorted = new ArrayList<>(users);
        Collections.sort(sorted, (a, b) -> Long.compare(b.createdAt, a.createdAt));

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        int n = Math.min(RECENT_COUNT, sorted.size());
        if (n == 0) {
            TextView empty = new TextView(requireContext());
            empty.setText("Chưa có người dùng nào.");
            empty.setPadding(0, 16, 0, 16);
            recentContainer.addView(empty);
            return;
        }
        for (int i = 0; i < n; i++) {
            UserProfile u = sorted.get(i);
            View row = inflater.inflate(R.layout.item_admin_recent_user, recentContainer, false);
            ((TextView) row.findViewById(R.id.tvRecentName)).setText(
                    u.fullName != null && !u.fullName.isEmpty() ? u.fullName : "Chưa cập nhật tên");
            ((TextView) row.findViewById(R.id.tvRecentEmail)).setText(u.email != null ? u.email : "");
            ((TextView) row.findViewById(R.id.tvRecentDate)).setText(
                    u.createdAt > 0 ? df.format(new Date(u.createdAt)) : "");
            recentContainer.addView(row);
        }
    }

    /** 5 người đăng nhập / mở app gần nhất. Người chưa có dữ liệu (lastLoginAt = 0) không hiện. */
    private void bindRecentLogins(List<UserProfile> users) {
        loginContainer.removeAllViews();
        List<UserProfile> active = new ArrayList<>();
        for (UserProfile u : users) {
            if (u.lastLoginAt > 0) active.add(u);
        }
        Collections.sort(active, (a, b) -> Long.compare(b.lastLoginAt, a.lastLoginAt));

        if (active.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("Chưa có dữ liệu. Hoạt động được ghi nhận từ lần đăng nhập tiếp theo của người dùng.");
            empty.setPadding(0, 16, 0, 16);
            loginContainer.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        SimpleDateFormat df = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        int n = Math.min(RECENT_COUNT, active.size());
        for (int i = 0; i < n; i++) {
            UserProfile u = active.get(i);
            View row = inflater.inflate(R.layout.item_admin_recent_user, loginContainer, false);
            ((TextView) row.findViewById(R.id.tvRecentName)).setText(
                    u.fullName != null && !u.fullName.isEmpty() ? u.fullName : "Chưa cập nhật tên");
            ((TextView) row.findViewById(R.id.tvRecentEmail)).setText(u.email != null ? u.email : "");
            ((TextView) row.findViewById(R.id.tvRecentDate)).setText(df.format(new Date(u.lastLoginAt)));
            loginContainer.addView(row);
        }
    }
}