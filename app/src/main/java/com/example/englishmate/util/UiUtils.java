package com.example.englishmate.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class UiUtils {
    private UiUtils() { }

    /**
     * Android 15+ bắt buộc app vẽ tràn viền (edge-to-edge): nội dung sẽ bị thanh trạng thái che.
     * Hàm này thêm padding bằng đúng chiều cao thanh hệ thống. Bàn phím (IME) cũng được tính
     * vào padding dưới để ô nhập (chat, form) không bị bàn phím che.
     */
    public static void applyInsets(View root, boolean includeBottom) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottom = includeBottom ? Math.max(bars.bottom, ime.bottom) : ime.bottom;
            v.setPadding(bars.left, bars.top, bars.right, bottom);
            return insets;
        });
    }

    public static String formatDate(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date(millis));
    }
}
