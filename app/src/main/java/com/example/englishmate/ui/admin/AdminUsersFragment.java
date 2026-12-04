package com.example.englishmate.ui.admin;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

/** Tab "Người dùng" của Admin: tìm kiếm, sửa và xoá dữ liệu người dùng (trước đây là AdminUsersActivity). */
public class AdminUsersFragment extends Fragment {
    private AuthManager authManager;
    private ProgressBar adminProgress;
    private TextView tvAdminEmpty, tvAdminCount;
    private TextInputEditText etAdminSearch;

    private final List<UserProfile> allUsers = new ArrayList<>();
    private UserAdapter adapter;

    private final String[] levels = {"A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao", "C1 - Thành thạo"};
    private final String[] goals = {"5 hoạt động / ngày", "10 hoạt động / ngày", "15 hoạt động / ngày", "20 hoạt động / ngày"};
    private final int[] goalValues = {5, 10, 15, 20};

    // Bộ lọc trình độ ("" = tất cả) và kiểu sắp xếp
    private static final String[] FILTER_LEVELS = {"A1", "A2", "B1", "B2", "C1"};
    private static final String[] SORT_LABELS = {"Mới đăng ký", "Đăng nhập gần đây", "Tên A-Z"};
    private String selectedLevel = "";
    private int sortMode = 0;
    private int levelChoice = 0;   // 0 = Tất cả, 1.. = FILTER_LEVELS[i-1]
    private TextView tvFilterLevel, tvFilterSort;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authManager = AuthManager.getInstance();

        adminProgress = view.findViewById(R.id.adminProgress);
        tvAdminEmpty = view.findViewById(R.id.tvAdminEmpty);
        tvAdminCount = view.findViewById(R.id.tvAdminCount);
        etAdminSearch = view.findViewById(R.id.etAdminSearch);
        RecyclerView rvAdminUsers = view.findViewById(R.id.rvAdminUsers);

        rvAdminUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new UserAdapter(new UserAdapter.Listener() {
            @Override
            public void onClick(UserProfile user) {
                showEditUserDialog(user);
            }

            @Override
            public void onDelete(UserProfile user) {
                confirmDeleteUser(user);
            }
        });
        rvAdminUsers.setAdapter(adapter);

        etAdminSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        setupFilters(view);
        loadUsers();
    }

    private void setupFilters(View view) {
        tvFilterLevel = view.findViewById(R.id.tvFilterLevel);
        tvFilterSort = view.findViewById(R.id.tvFilterSort);

        String[] levelItems = new String[FILTER_LEVELS.length + 1];
        levelItems[0] = "Tất cả";
        System.arraycopy(FILTER_LEVELS, 0, levelItems, 1, FILTER_LEVELS.length);

        view.findViewById(R.id.btnFilterLevel).setOnClickListener(v ->
                showChoiceDialog("Lọc theo trình độ", levelItems, levelChoice, which -> {
                    levelChoice = which;
                    selectedLevel = which == 0 ? "" : FILTER_LEVELS[which - 1];
                    updateFilterLabels();
                    refilter();
                }));

        view.findViewById(R.id.btnFilterSort).setOnClickListener(v ->
                showChoiceDialog("Sắp xếp theo", SORT_LABELS, sortMode, which -> {
                    sortMode = which;
                    updateFilterLabels();
                    refilter();
                }));

        updateFilterLabels();
    }

    private void updateFilterLabels() {
        tvFilterLevel.setText(levelChoice == 0 ? "Tất cả" : FILTER_LEVELS[levelChoice - 1]);
        tvFilterSort.setText(SORT_LABELS[sortMode]);
    }

    private void showChoiceDialog(String title, String[] items, int checked, IntConsumer onPick) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    dialog.dismiss();
                    onPick.accept(which);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void refilter() {
        filterUsers(etAdminSearch.getText() != null ? etAdminSearch.getText().toString() : "");
    }

    private static String levelKey(String level) {
        if (level == null) return "";
        String head = level.trim().toUpperCase(Locale.ROOT);
        for (String k : FILTER_LEVELS) {
            if (head.startsWith(k)) return k;
        }
        return "";
    }

    private boolean alive() {
        return isAdded() && getView() != null;
    }

    private void loadUsers() {
        adminProgress.setVisibility(View.VISIBLE);
        authManager.getAllUsers(new AuthManager.UsersCallBack() {
            @Override
            public void onSuccess(List<UserProfile> users) {
                if (!alive()) return;
                adminProgress.setVisibility(View.GONE);
                allUsers.clear();
                if (users != null) {
                    allUsers.addAll(users);
                }
                filterUsers(etAdminSearch.getText() != null ? etAdminSearch.getText().toString() : "");
            }

            @Override
            public void onFailure(String errorMessage) {
                if (!alive()) return;
                adminProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Lỗi tải danh sách: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void filterUsers(String query) {
        List<UserProfile> filtered = new ArrayList<>();
        String q = query.toLowerCase().trim();
        for (UserProfile u : allUsers) {
            if (!selectedLevel.isEmpty() && !selectedLevel.equals(levelKey(u.level))) continue;
            String name = u.fullName != null ? u.fullName.toLowerCase() : "";
            String email = u.email != null ? u.email.toLowerCase() : "";
            if (q.isEmpty() || name.contains(q) || email.contains(q)) {
                filtered.add(u);
            }
        }

        if (sortMode == 1) {
            Collections.sort(filtered, (a, b) -> Long.compare(b.lastLoginAt, a.lastLoginAt));
        } else if (sortMode == 2) {
            Collections.sort(filtered, (a, b) -> {
                String x = a.fullName == null ? "" : a.fullName.trim().toLowerCase();
                String y = b.fullName == null ? "" : b.fullName.trim().toLowerCase();
                // Người chưa có tên xuống cuối
                if (x.isEmpty() != y.isEmpty()) return x.isEmpty() ? 1 : -1;
                return x.compareTo(y);
            });
        } else {
            Collections.sort(filtered, (a, b) -> Long.compare(b.createdAt, a.createdAt));
        }

        adapter.submitList(filtered);
        tvAdminCount.setText("Hiển thị " + filtered.size() + " / " + allUsers.size() + " người dùng");
        tvAdminEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showEditUserDialog(UserProfile user) {
        if (user == null) return;
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_admin_edit_user, null);
        TextView tvDlgEmail = dialogView.findViewById(R.id.tvDlgEmail);
        TextInputEditText etDlgName = dialogView.findViewById(R.id.etDlgName);
        Spinner spDlgLevel = dialogView.findViewById(R.id.spDlgLevel);
        Spinner spDlgGoal = dialogView.findViewById(R.id.spDlgGoal);
        View roleSection = dialogView.findViewById(R.id.roleSection);
        if (roleSection != null) roleSection.setVisibility(View.GONE);

        tvDlgEmail.setText("Email: " + (user.email != null ? user.email : ""));
        etDlgName.setText(user.fullName != null ? user.fullName : "");

        spDlgLevel.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, levels));
        spDlgGoal.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, goals));

        int levelIdx = 0;
        if (user.level != null) {
            for (int i = 0; i < levels.length; i++) {
                if (levels[i].startsWith(user.level.substring(0, Math.min(2, user.level.length())))) {
                    levelIdx = i;
                    break;
                }
            }
        }
        spDlgLevel.setSelection(levelIdx);

        int goalIdx = 1;
        for (int i = 0; i < goalValues.length; i++) {
            if (goalValues[i] == user.dailyGoal) {
                goalIdx = i;
                break;
            }
        }
        spDlgGoal.setSelection(goalIdx);

        // Vai trò không được chỉnh từ app: quyền Admin phải được cấp bằng Firebase Custom Claims.

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chỉnh sửa người dùng")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = etDlgName.getText() != null ? etDlgName.getText().toString().trim() : "";
                    if (newName.isEmpty()) {
                        Toast.makeText(requireContext(), "Họ tên không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int selectedLevelPos = spDlgLevel.getSelectedItemPosition();
                    int selectedGoalPos = spDlgGoal.getSelectedItemPosition();
                    String newLevel = (selectedLevelPos >= 0 && selectedLevelPos < levels.length) ? levels[selectedLevelPos] : "A1 - Mới bắt đầu";
                    int newGoal = (selectedGoalPos >= 0 && selectedGoalPos < goalValues.length) ? goalValues[selectedGoalPos] : 10;

                    adminProgress.setVisibility(View.VISIBLE);
                    authManager.adminUpdateUser(user.userId, newName, newLevel, newGoal, new AuthManager.AuthCallBack() {
                        @Override
                        public void onSuccess() {
                            if (!alive()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            if (!alive()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Lỗi cập nhật: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void confirmDeleteUser(UserProfile user) {
        String currentAdminId = authManager.getCurrentUserId();
        if (currentAdminId != null && currentAdminId.equals(user.userId)) {
            Toast.makeText(requireContext(), "Bạn không thể xóa tài khoản của chính mình.", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa dữ liệu người dùng")
                .setMessage("Bạn có chắc chắn muốn xóa dữ liệu của \"" + (user.fullName != null ? user.fullName : user.email) + "\"?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    adminProgress.setVisibility(View.VISIBLE);
                    authManager.adminDeleteUserData(user.userId, new AuthManager.AuthCallBack() {
                        @Override
                        public void onSuccess() {
                            if (!alive()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Đã xóa hồ sơ và tài liệu tiến độ gốc. Tài khoản đăng nhập vẫn còn.", Toast.LENGTH_LONG).show();
                            loadUsers();
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            if (!alive()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(requireContext(), "Lỗi xóa: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    static class UserAdapter extends ListAdapter<UserProfile, UserAdapter.UserViewHolder> {
        interface Listener {
            void onClick(UserProfile user);
            void onDelete(UserProfile user);
        }

        private final Listener listener;

        protected UserAdapter(Listener listener) {
            super(DIFF_CALLBACK);
            this.listener = listener;
        }

        private static final DiffUtil.ItemCallback<UserProfile> DIFF_CALLBACK = new DiffUtil.ItemCallback<UserProfile>() {
            @Override
            public boolean areItemsTheSame(@NonNull UserProfile oldItem, @NonNull UserProfile newItem) {
                return oldItem.userId != null && oldItem.userId.equals(newItem.userId);
            }

            @Override
            public boolean areContentsTheSame(@NonNull UserProfile oldItem, @NonNull UserProfile newItem) {
                return Objects.equals(oldItem.fullName, newItem.fullName)
                        && Objects.equals(oldItem.email, newItem.email)
                        && Objects.equals(oldItem.level, newItem.level)
                        && oldItem.dailyGoal == newItem.dailyGoal
                        && oldItem.lastLoginAt == newItem.lastLoginAt
                        && Objects.equals(oldItem.role, newItem.role);
            }
        };

        @NonNull
        @Override
        public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
            return new UserViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
            UserProfile user = getItem(position);
            String name = user.fullName != null && !user.fullName.isEmpty() ? user.fullName : "Chưa cập nhật tên";
            String email = user.email != null ? user.email : "";
            String lastLogin = user.lastLoginAt > 0
                    ? new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                    .format(new java.util.Date(user.lastLoginAt))
                    : "chưa ghi nhận";
            String meta = "Trình độ: " + (user.level != null ? user.level : "A1") + "  •  Mục tiêu: " + user.dailyGoal + "/ngày"
                    + "\nĐăng nhập gần nhất: " + lastLogin;

            holder.tvName.setText(name);
            holder.tvEmail.setText(email);
            holder.tvMeta.setText(meta);

            holder.itemView.setOnClickListener(v -> listener.onClick(user));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));
        }

        static class UserViewHolder extends RecyclerView.ViewHolder {
            final TextView tvName, tvEmail, tvMeta;
            final ImageButton btnDelete;

            UserViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvAdminName);
                tvEmail = itemView.findViewById(R.id.tvAdminEmail);
                tvMeta = itemView.findViewById(R.id.tvAdminMeta);
                btnDelete = itemView.findViewById(R.id.btnAdminDelete);
            }
        }
    }
}