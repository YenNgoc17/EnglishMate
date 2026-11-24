package com.example.englishmate.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class TtsHelper {
    private TextToSpeech tts;
    private boolean ready = false;
    private boolean initialized = false;

    public TtsHelper(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            initialized = true;
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int r = tts.setLanguage(Locale.US);
                ready = (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });
    }

    /** true nếu đã khởi tạo xong (dù có hỗ trợ tiếng Anh hay không). */
    public boolean isInitialized() { return initialized; }

    public void setUk(boolean uk) {
        if (tts == null || !ready) return;
        tts.setLanguage(uk ? Locale.UK : Locale.US);
    }

    public void setRate(float rate) {
        if (tts != null) tts.setSpeechRate(rate);
    }

    public boolean speak(String text) {
        if (!ready || tts == null || text == null || text.isEmpty()) return false;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "englishmate_tts");
        return true;
    }

    /** Thông báo phù hợp khi speak() trả về false. */
    public String errorMessage() {
        return initialized ? "Thiết bị chưa hỗ trợ giọng đọc tiếng Anh"
                : "Đang chuẩn bị giọng đọc, hãy thử lại sau giây lát";
    }

    public void shutdown() {
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        ready = false;
    }
}