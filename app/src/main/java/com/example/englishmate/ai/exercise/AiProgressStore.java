package com.example.englishmate.ai.exercise;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AiProgressStore {
    private static final String FILE = "ai_progress";
    private static final int MAX_MISTAKES = 14;
    private static final String SEP = "\u001F";

    private final SharedPreferences prefs;

    public AiProgressStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public List<String> mistakes() {
        String raw = prefs.getString("mistakes", "");
        List<String> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String s : raw.split(SEP)) if (!s.trim().isEmpty()) out.add(s);
        return out;
    }

    public void addMistakes(List<String> items) {
        List<String> all = new ArrayList<>();
        for (String s : items) if (s != null && !s.trim().isEmpty()) all.add(s.trim());
        for (String s : mistakes()) if (!all.contains(s)) all.add(s);
        if (all.size() > MAX_MISTAKES) all = new ArrayList<>(all.subList(0, MAX_MISTAKES));
        prefs.edit().putString("mistakes", String.join(SEP, all)).apply();
    }

    public int totalXp() {
        return prefs.getInt("xp", 0);
    }

    public int streak() {
        return prefs.getInt("streak", 0);
    }

    public int lastPercent() {
        return prefs.getInt("lastPercent", -1);
    }

    public boolean recordSession(int xpGained, int percent) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = fmt.format(new Date());
        String last = prefs.getString("lastDay", "");
        int streak = prefs.getInt("streak", 0);
        boolean increased = false;
        if (!today.equals(last)) {
            Calendar y = Calendar.getInstance();
            y.add(Calendar.DAY_OF_YEAR, -1);
            streak = fmt.format(y.getTime()).equals(last) ? streak + 1 : 1;
            increased = true;
        }
        prefs.edit()
                .putInt("xp", totalXp() + xpGained)
                .putInt("streak", streak)
                .putString("lastDay", today)
                .putInt("lastPercent", percent)
                .apply();
        return increased;
    }
}
