package com.example.englishmate.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lưu vài thiết lập nhỏ trên máy bằng SharedPreferences (không cần bảng Room mới):
 * - mục học gần nhất (cho nút "Làm tiếp"),
 * - từ của hôm nay (cố định trong ngày),
 * - mốc đếm số từ đã thuộc đầu ngày (cho mục tiêu mỗi ngày).
 */
public final class LearnPrefs {
    private LearnPrefs() { }

    private static final String FILE = "englishmate_prefs";
    private static final String KEY_LAST_SECTION = "last_section";
    private static final String KEY_DAILY_DAY = "daily_word_day";
    private static final String KEY_DAILY_ID = "daily_word_id";
    private static final String KEY_GOAL_DAY = "goal_day";
    private static final String KEY_GOAL_BASE = "goal_baseline";
    private static final String KEY_ACTIVITY_DAY = "activity_day";
    private static final String KEY_ACTIVITY_COUNT = "activity_count";

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    private static String today() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    // ---- Làm tiếp ----
    public static int getLastSection(Context c, int defaultSection) {
        return sp(c).getInt(KEY_LAST_SECTION, defaultSection);
    }

    public static void setLastSection(Context c, int section) {
        sp(c).edit().putInt(KEY_LAST_SECTION, section).apply();
    }

    // ---- Từ của hôm nay ----
    /** Trả về id từ đã chọn cho hôm nay, hoặc -1 nếu hôm nay chưa chọn. */
    public static long getDailyWordId(Context c) {
        SharedPreferences p = sp(c);
        return today().equals(p.getString(KEY_DAILY_DAY, "")) ? p.getLong(KEY_DAILY_ID, -1) : -1;
    }

    public static void setDailyWordId(Context c, long id) {
        sp(c).edit().putString(KEY_DAILY_DAY, today()).putLong(KEY_DAILY_ID, id).apply();
    }


    /** Ghi nhận một hoạt động học hoàn thành trong ngày. */
    public static void addDailyActivity(Context c) {
        SharedPreferences p = sp(c);
        String day = today();
        int count = day.equals(p.getString(KEY_ACTIVITY_DAY, ""))
                ? p.getInt(KEY_ACTIVITY_COUNT, 0) : 0;
        p.edit().putString(KEY_ACTIVITY_DAY, day).putInt(KEY_ACTIVITY_COUNT, count + 1).apply();
    }

    /** Tổng hoạt động học đã hoàn thành hôm nay. */
    public static int activitiesToday(Context c) {
        SharedPreferences p = sp(c);
        return today().equals(p.getString(KEY_ACTIVITY_DAY, ""))
                ? p.getInt(KEY_ACTIVITY_COUNT, 0) : 0;
    }

    // ---- Mục tiêu mỗi ngày ----
    /**
     * Số từ đã thuộc thêm được trong hôm nay (ước lượng).
     * Cách tính: lần đầu mỗi ngày ghi lại số từ đã thuộc làm mốc; số hôm nay = hiện tại - mốc.
     * Nếu người dùng bỏ đánh dấu làm số hiện tại thấp hơn mốc thì hạ mốc xuống để không âm.
     * Chỉ gọi khi đã có số "đã thuộc" thật từ Room (đừng gọi với giá trị 0 chưa tải xong).
     */
    public static int learnedToday(Context c, int learnedNow) {
        SharedPreferences p = sp(c);
        String day = today();
        int base = p.getInt(KEY_GOAL_BASE, 0);
        if (!day.equals(p.getString(KEY_GOAL_DAY, ""))) {
            base = learnedNow;
            p.edit().putString(KEY_GOAL_DAY, day).putInt(KEY_GOAL_BASE, base).apply();
        } else if (learnedNow < base) {
            base = learnedNow;
            p.edit().putInt(KEY_GOAL_BASE, base).apply();
        }
        return learnedNow - base;
    }
}
