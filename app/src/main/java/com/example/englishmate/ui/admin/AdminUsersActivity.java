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
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishmate.R;
import com.example.englishmate.data.AuthManager;
import com.example.englishmate.data.entity.UserProfile;
import com.example.englishmate.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AdminUsersActivity extends AppCompatActivity {
    private AuthManager authManager;
    private ProgressBar adminProgress;
    private TextView tvAdminEmpty, tvAdminCount;
    private TextInputEditText etAdminSearch;

    private final List<UserProfile> allUsers = new ArrayList<>();
    private UserAdapter adapter;

    private final String[] levels = {"A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao", "C1 - Thành thạo"};
    private final String[] goals = {"5 hoạt động / ngày", "10 hoạt động / ngày", "15 hoạt động / ngày", "20 hoạt động / ngày"};
    private final int[] goalValues = {5, 10, 15, 20};
    private final String[] roles = {UserProfile.ROLE_USER, UserProfile.ROLE_ADMIN};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);
        UiUtils.applyInsets(findViewById(R.id.admin_root), true);

        authManager = AuthManager.getInstance();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        adminProgress = findViewById(R.id.adminProgress);
        tvAdminEmpty = findViewById(R.id.tvAdminEmpty);
        tvAdminCount = findViewById(R.id.tvAdminCount);
        etAdminSearch = findViewById(R.id.etAdminSearch);
        RecyclerView rvAdminUsers = findViewById(R.id.rvAdminUsers);

        rvAdminUsers.setLayoutManager(new LinearLayoutManager(this));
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

        loadUsers();
    }

    private void loadUsers() {
        adminProgress.setVisibility(View.VISIBLE);
        authManager.getAllUsers(new AuthManager.UsersCallBack() {
            @Override
            public void onSuccess(List<UserProfile> users) {
                if (isFinishing() || isDestroyed()) return;
                adminProgress.setVisibility(View.GONE);
                allUsers.clear();
                if (users != null) {
                    allUsers.addAll(users);
                }
                filterUsers(etAdminSearch.getText() != null ? etAdminSearch.getText().toString() : "");
            }

            @Override
            public void onFailure(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                adminProgress.setVisibility(View.GONE);
                Toast.makeText(AdminUsersActivity.this, "Lỗi tải danh sách: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void filterUsers(String query) {
        List<UserProfile> filtered = new ArrayList<>();
        String q = query.toLowerCase().trim();
        for (UserProfile u : allUsers) {
            String name = u.fullName != null ? u.fullName.toLowerCase() : "";
            String email = u.email != null ? u.email.toLowerCase() : "";
            if (q.isEmpty() || name.contains(q) || email.contains(q)) {
                filtered.add(u);
            }
        }
        adapter.submitList(filtered);
        tvAdminCount.setText("Tổng số: " + filtered.size() + " người dùng");
        tvAdminEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showEditUserDialog(UserProfile user) {
        if (user == null) return;
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_edit_user, null);
        TextView tvDlgEmail = dialogView.findViewById(R.id.tvDlgEmail);
        TextInputEditText etDlgName = dialogView.findViewById(R.id.etDlgName);
        Spinner spDlgLevel = dialogView.findViewById(R.id.spDlgLevel);
        Spinner spDlgGoal = dialogView.findViewById(R.id.spDlgGoal);
        Spinner spDlgRole = dialogView.findViewById(R.id.spDlgRole);
        TextView tvDlgRoleNote = dialogView.findViewById(R.id.tvDlgRoleNote);

        tvDlgEmail.setText("Email: " + (user.email != null ? user.email : ""));
        etDlgName.setText(user.fullName != null ? user.fullName : "");

        spDlgLevel.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, levels));
        spDlgGoal.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, goals));
        spDlgRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));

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

        int roleIdx = 0;
        if (UserProfile.ROLE_ADMIN.equals(user.role)) {
            roleIdx = 1;
        }
        spDlgRole.setSelection(roleIdx);

        String currentAdminId = authManager.getCurrentUserId();
        boolean isSelf = currentAdminId != null && currentAdminId.equals(user.userId);
        if (isSelf) {
            tvDlgRoleNote.setVisibility(View.VISIBLE);
            spDlgRole.setEnabled(false);
        } else {
            tvDlgRoleNote.setVisibility(View.GONE);
            spDlgRole.setEnabled(true);
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chỉnh sửa người dùng")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = etDlgName.getText() != null ? etDlgName.getText().toString().trim() : "";
                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Họ tên không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int selectedLevelPos = spDlgLevel.getSelectedItemPosition();
                    int selectedGoalPos = spDlgGoal.getSelectedItemPosition();
                    int selectedRolePos = spDlgRole.getSelectedItemPosition();

                    String newLevel = (selectedLevelPos >= 0 && selectedLevelPos < levels.length) ? levels[selectedLevelPos] : "A1 - Mới bắt đầu";
                    int newGoal = (selectedGoalPos >= 0 && selectedGoalPos < goalValues.length) ? goalValues[selectedGoalPos] : 10;
                    String newRole = isSelf ? user.role : ((selectedRolePos >= 0 && selectedRolePos < roles.length) ? roles[selectedRolePos] : UserProfile.ROLE_USER);

                    adminProgress.setVisibility(View.VISIBLE);
                    authManager.adminUpdateUser(user.userId, newName, newLevel, newGoal, newRole, new AuthManager.AuthCallBack() {
                        @Override
                        public void onSuccess() {
                            if (isFinishing() || isDestroyed()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(AdminUsersActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            if (isFinishing() || isDestroyed()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(AdminUsersActivity.this, "Lỗi cập nhật: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void confirmDeleteUser(UserProfile user) {
        String currentAdminId = authManager.getCurrentUserId();
        if (currentAdminId != null && currentAdminId.equals(user.userId)) {
            Toast.makeText(this, "Bạn không thể xóa tài khoản của chính mình.", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa dữ liệu người dùng")
                .setMessage("Bạn có chắc chắn muốn xóa dữ liệu của \"" + (user.fullName != null ? user.fullName : user.email) + "\"?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    adminProgress.setVisibility(View.VISIBLE);
                    authManager.adminDeleteUserData(user.userId, new AuthManager.AuthCallBack() {
                        @Override
                        public void onSuccess() {
                            if (isFinishing() || isDestroyed()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(AdminUsersActivity.this, "Đã xóa dữ liệu người dùng", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            if (isFinishing() || isDestroyed()) return;
                            adminProgress.setVisibility(View.GONE);
                            Toast.makeText(AdminUsersActivity.this, "Lỗi xóa: " + errorMessage, Toast.LENGTH_SHORT).show();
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
            String roleStr = UserProfile.ROLE_ADMIN.equals(user.role) ? "ADMIN" : "Thành viên";
            String meta = "Trình độ: " + (user.level != null ? user.level : "A1") + "  •  Vai trò: " + roleStr + "  •  Mục tiêu: " + user.dailyGoal + "/ngày";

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
