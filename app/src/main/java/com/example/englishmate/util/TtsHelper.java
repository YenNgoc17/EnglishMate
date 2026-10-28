package com.example.englishmate.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

/** Bọc Android TextToSpeech: đọc từ/câu tiếng Anh. */
public class TtsHelper {
    private TextToSpeech tts;
    private boolean ready = false;

    public TtsHelper(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(Locale.US);
                ready = (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });
    }

    /** @return false nếu thiết bị chưa có/không hỗ trợ giọng đọc tiếng Anh. */
    public boolean speak(String text) {
        if (!ready || tts == null || text == null || text.isEmpty()) return false;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "englishmate_tts");
        return true;
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        ready = false;
    }
}