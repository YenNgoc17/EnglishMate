package com.example.englishmate.util;

import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class UiUtils {
    private UiUtils() { }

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

}