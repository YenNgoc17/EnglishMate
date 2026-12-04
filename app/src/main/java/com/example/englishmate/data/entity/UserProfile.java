package com.example.englishmate.data.entity;

public class UserProfile {
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    public String userId;
    public String fullName;
    public String email;
    public String level; // "A1 - Mới bắt đầu", "A2 - Cơ bản", "B1 - Trung cấp", "B2 - Nâng cao"
    public int dailyGoal;
    public String avatarUrl;
    public long createdAt;
    /** Lần đăng nhập / mở app gần nhất (millis). 0 = chưa ghi nhận. Do app tự ghi, dùng cho thống kê của Admin. */
    public long lastLoginAt;
    /** "user" (mặc định) hoặc "admin". Chỉ đổi được bởi admin / trong Firebase Console (xem firestore.rules). */
    public String role = ROLE_USER;

    public UserProfile() {
    }

    public UserProfile(String userId, String fullName, String email, String level, int dailyGoal, String avatarUrl, long createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.level = level;
        this.dailyGoal = dailyGoal;
        this.avatarUrl = avatarUrl;
        this.createdAt = createdAt;
    }

    public UserProfile(String userId, String fullName, String email){
        this(userId, fullName, email, "A1 - Beginner", 10, "", System.currentTimeMillis());
    }

    // Tên cố ý KHÔNG bắt đầu bằng get/is để Firestore không coi nó là một trường dữ liệu.
    public boolean hasAdminRole() {
        return ROLE_ADMIN.equals(role);
    }
}