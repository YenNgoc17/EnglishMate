package com.example.englishmate.ai.agent;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.example.englishmate.data.provider.EnglishMateContract;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Các "công cụ" (tool) mà AI agent được phép dùng. Khai báo tool nằm ở backend
 * (AiAgentService); phần THỰC THI nằm ở đây vì dữ liệu học nằm trên máy người dùng.
 *
 * Mọi tool đều đi qua ContentResolver -> EnglishMateProvider (đúng tinh thần Content Provider).
 * Mỗi tool trả về một JsonObject (sẽ được gửi lại cho model dưới dạng functionResponse).
 */
public class AgentTools {
    private final ContentResolver cr;

    public AgentTools(Context context) {
        this.cr = context.getApplicationContext().getContentResolver();
    }

    /** Chạy tool theo tên; không bao giờ ném exception — lỗi được trả về dưới dạng {"error": ...}. */
    public JsonObject execute(String name, JsonObject args) {
        try {
            if (args == null) args = new JsonObject();
            switch (name) {
                case "get_learning_stats": return getStats();
                case "search_words": return searchWords(args);
                case "get_quiz_history": return getQuizHistory(args);
                case "add_word": return addWord(args);
                case "set_bookmark": return updateFlag(args, EnglishMateContract.Words.IS_BOOKMARKED, "bookmarked");
                case "mark_word_learned": return updateFlag(args, EnglishMateContract.Words.IS_LEARNED, "learned");
                default: return error("Tool không tồn tại: " + name);
            }
        } catch (Exception e) {
            return error(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
    }

    // ---------------------------------------------------------------- tools
    private JsonObject getStats() {
        try (Cursor c = cr.query(EnglishMateContract.Stats.CONTENT_URI, null, null, null, null)) {
            JsonObject o = new JsonObject();
            if (c != null && c.moveToFirst()) {
                for (int i = 0; i < c.getColumnCount(); i++) {
                    String col = c.getColumnName(i);
                    if (col.equals("avgScore")) o.addProperty(col, Math.round(c.getDouble(i) * 10) / 10.0);
                    else o.addProperty(col, c.getLong(i));
                }
            }
            return o;
        }
    }

    private JsonObject searchWords(JsonObject a) {
        StringBuilder sel = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        String kw = str(a, "keyword");
        if (kw != null) {
            sel.append(" AND (LOWER(word) LIKE ? OR LOWER(meaning) LIKE ?)");
            String like = "%" + kw.toLowerCase(Locale.ROOT) + "%";
            args.add(like);
            args.add(like);
        }
        String topic = str(a, "topic");
        if (topic != null) {
            sel.append(" AND LOWER(topic) LIKE ?");
            args.add("%" + topic.toLowerCase(Locale.ROOT) + "%");
        }
        if (bool(a, "only_bookmarked", false)) sel.append(" AND isBookmarked = 1");
        boolean unlearned = bool(a, "only_unlearned", false);
        if (unlearned) sel.append(" AND isLearned = 0");
        int limit = clamp(intVal(a, "limit", 10), 1, 20);

        Uri uri = EnglishMateContract.Words.CONTENT_URI.buildUpon()
                .appendQueryParameter("limit", String.valueOf(limit)).build();
        String[] proj = {"word", "meaning", "example", "topic", "partOfSpeech", "isLearned", "isBookmarked"};
        JsonArray arr = new JsonArray();
        try (Cursor c = cr.query(uri, proj, sel.toString(), args.toArray(new String[0]),
                unlearned ? "RANDOM()" : "word ASC")) {
            while (c != null && c.moveToNext()) {
                JsonObject w = new JsonObject();
                w.addProperty("word", c.getString(0));
                w.addProperty("meaning", c.getString(1));
                w.addProperty("example", c.getString(2));
                w.addProperty("topic", c.getString(3));
                w.addProperty("partOfSpeech", c.getString(4));
                w.addProperty("learned", c.getInt(5) == 1);
                w.addProperty("bookmarked", c.getInt(6) == 1);
                arr.add(w);
            }
        }
        JsonObject o = new JsonObject();
        o.addProperty("count", arr.size());
        o.add("words", arr);
        return o;
    }

    private JsonObject getQuizHistory(JsonObject a) {
        int limit = clamp(intVal(a, "limit", 10), 1, 30);
        Uri uri = EnglishMateContract.History.CONTENT_URI.buildUpon()
                .appendQueryParameter("limit", String.valueOf(limit)).build();
        String[] proj = {"topic", "score", "correctAnswers", "totalQuestions", "completedAt"};
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        JsonArray arr = new JsonArray();
        try (Cursor c = cr.query(uri, proj, null, null, "completedAt DESC")) {
            while (c != null && c.moveToNext()) {
                JsonObject r = new JsonObject();
                r.addProperty("topic", c.getString(0));
                r.addProperty("score_out_of_10", Math.round(c.getDouble(1) * 10) / 10.0);
                r.addProperty("correct", c.getInt(2));
                r.addProperty("total", c.getInt(3));
                r.addProperty("date", fmt.format(new Date(c.getLong(4))));
                arr.add(r);
            }
        }
        JsonObject o = new JsonObject();
        o.addProperty("count", arr.size());
        o.add("results", arr);
        return o;
    }

    private JsonObject addWord(JsonObject a) {
        ContentValues v = new ContentValues();
        v.put(EnglishMateContract.Words.WORD, str(a, "word"));
        v.put(EnglishMateContract.Words.MEANING, str(a, "meaning"));
        v.put(EnglishMateContract.Words.EXAMPLE, str(a, "example"));
        v.put(EnglishMateContract.Words.PART_OF_SPEECH, str(a, "part_of_speech"));
        v.put(EnglishMateContract.Words.TOPIC, str(a, "topic"));
        Uri created = cr.insert(EnglishMateContract.Words.CONTENT_URI, v);
        if (created == null) return error("Không thêm được từ.");
        JsonObject o = new JsonObject();
        o.addProperty("added", true);
        o.addProperty("word", str(a, "word"));
        return o;
    }

    private JsonObject updateFlag(JsonObject a, String column, String argName) {
        String word = str(a, "word");
        if (word == null) return error("Thiếu tham số 'word'.");
        ContentValues v = new ContentValues();
        v.put(column, bool(a, argName, true));
        int n = cr.update(EnglishMateContract.Words.CONTENT_URI, v,
                "LOWER(word) = LOWER(?)", new String[]{word});
        if (n == 0) return error("Không tìm thấy từ '" + word + "' trong sổ từ.");
        JsonObject o = new JsonObject();
        o.addProperty("updated", true);
        o.addProperty("word", word);
        o.addProperty(argName, bool(a, argName, true));
        return o;
    }

    // ---------------------------------------------------------------- helpers
    private static JsonObject error(String msg) {
        JsonObject o = new JsonObject();
        o.addProperty("error", msg);
        return o;
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        if (e == null || e.isJsonNull()) return null;
        String s = e.getAsString().trim();
        return s.isEmpty() ? null : s;
    }

    private static boolean bool(JsonObject o, String key, boolean def) {
        JsonElement e = o.get(key);
        if (e == null || e.isJsonNull()) return def;
        try { return e.getAsBoolean(); } catch (Exception ex) { return def; }
    }

    private static int intVal(JsonObject o, String key, int def) {
        JsonElement e = o.get(key);
        if (e == null || e.isJsonNull()) return def;
        try { return e.getAsInt(); } catch (Exception ex) { return def; }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}