package com.example.usernavigationandworkingwithmenus.util;

import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Prikaz od roba do roba (edge-to-edge): naslovna vrstica dobi zgornji odmik statusne vrstice,
 * vsebina pa spodnji odmik navigacijske vrstice oziroma tipkovnice.
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    public static void apply(View root, @Nullable View appBar) {
        final int left = root.getPaddingLeft();
        final int right = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();
        final int appBarTop = appBar != null ? appBar.getPaddingTop() : 0;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(left + bars.left, v.getPaddingTop(), right + bars.right,
                    bottom + Math.max(bars.bottom, ime.bottom));
            if (appBar != null) {
                appBar.setPadding(appBar.getPaddingLeft(), appBarTop + bars.top,
                        appBar.getPaddingRight(), appBar.getPaddingBottom());
            }
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
