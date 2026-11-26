package com.example.englishmate.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Lưu vài thiết lập nhỏ trên máy bằng SharedPreferences (không cần bảng Room mới):
 * - mục học gần nhất (cho nút "Làm tiếp", tách theo tài khoản),
 * - từ của hôm nay (cố định trong ngày và theo tài khoản),
 * - bộ đếm hoạt động trong ngày (tách theo tài khoản; chỉ reset bộ đếm ngày).
 */
public final class LearnPrefs {
    private LearnPrefs() { }

    private static final String FILE = "englishmate_prefs";
    private static final String KEY_LAST_SECTION = "last_section";
    private static final String KEY_DAILY_DAY = "daily_word_day";
    private static final String KEY_DAILY_ID = "daily_word_id";
    private static final String KEY_ACTIVITY_DAY = "activity_day";
    private static final String KEY_ACTIVITY_COUNT = "activity_count";

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Tạo khóa riêng cho từng tài khoản để không dùng chung tiến độ giữa các UID. */
    private static String userKey(String key) {
        String uid = FirebaseAuth.getInstance().getCurrentUser() == null
                ? "guest"
                : FirebaseAuth.getInstance().getCurrentUser().getUid();
        return key + "_" + uid;
    }

    private static String today() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    // ---- Làm tiếp ----
    public static int getLastSection(Context c, int defaultSection) {
        return sp(c).getInt(userKey(KEY_LAST_SECTION), defaultSection);
    }

    public static void setLastSection(Context c, int section) {
        sp(c).edit().putInt(userKey(KEY_LAST_SECTION), section).apply();
    }

    // ---- Từ của hôm nay ----
    /** Trả về id từ đã chọn cho hôm nay, hoặc -1 nếu hôm nay chưa chọn. */
    public static long getDailyWordId(Context c) {
        SharedPreferences p = sp(c);
        return today().equals(p.getString(userKey(KEY_DAILY_DAY), "")) ? p.getLong(userKey(KEY_DAILY_ID), -1) : -1;
    }

    public static void setDailyWordId(Context c, long id) {
        sp(c).edit().putString(userKey(KEY_DAILY_DAY), today()).putLong(userKey(KEY_DAILY_ID), id).apply();
    }


    /** Ghi nhận một hoạt động học hoàn thành trong ngày. */
    public static void addDailyActivity(Context c) {
        SharedPreferences p = sp(c);
        String day = today();
        int count = day.equals(p.getString(userKey(KEY_ACTIVITY_DAY), ""))
                ? p.getInt(userKey(KEY_ACTIVITY_COUNT), 0) : 0;
        p.edit().putString(userKey(KEY_ACTIVITY_DAY), day).putInt(userKey(KEY_ACTIVITY_COUNT), count + 1).apply();
    }

    /** Tổng hoạt động học đã hoàn thành hôm nay. */
    public static int activitiesToday(Context c) {
        SharedPreferences p = sp(c);
        return today().equals(p.getString(userKey(KEY_ACTIVITY_DAY), ""))
                ? p.getInt(userKey(KEY_ACTIVITY_COUNT), 0) : 0;
    }

    // Không reset wordLearned/lessonDone/quiz history ở đây. Các số liệu tích lũy
    // được giữ trong Room; phương thức này chỉ quản lý bộ đếm hoạt động hằng ngày.

}
