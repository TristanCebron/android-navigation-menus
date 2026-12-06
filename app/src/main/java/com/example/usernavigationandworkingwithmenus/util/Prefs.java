package com.example.usernavigationandworkingwithmenus.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Trajno shranjevanje nastavitev (SharedPreferences).
 */
public final class Prefs {

    private static final String FILE = "nastavitve";

    private static final String KEY_THEME = "theme";
    private static final String KEY_FONT = "font_size";
    private static final String KEY_VIEW = "default_view";
    private static final String KEY_SORT = "default_sort";
    private static final String KEY_SHOW_FEATURED = "show_featured";

    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    public static final int FONT_SMALL = 0;
    public static final int FONT_NORMAL = 1;
    public static final int FONT_LARGE = 2;
    private static final float[] FONT_SCALES = {0.9f, 1.0f, 1.15f};

    public static final int VIEW_LIST = 0;
    public static final int VIEW_GRID = 1;

    private Prefs() {
    }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static int getTheme(Context c) {
        return sp(c).getInt(KEY_THEME, THEME_SYSTEM);
    }

    public static void setTheme(Context c, int theme) {
        sp(c).edit().putInt(KEY_THEME, theme).apply();
    }

    public static void applyTheme(int theme) {
        int mode;
        if (theme == THEME_LIGHT) {
            mode = AppCompatDelegate.MODE_NIGHT_NO;
        } else if (theme == THEME_DARK) {
            mode = AppCompatDelegate.MODE_NIGHT_YES;
        } else {
            mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode);
        }
    }

    public static int getFontSize(Context c) {
        int v = sp(c).getInt(KEY_FONT, FONT_NORMAL);
        return (v < 0 || v >= FONT_SCALES.length) ? FONT_NORMAL : v;
    }

    public static void setFontSize(Context c, int size) {
        sp(c).edit().putInt(KEY_FONT, size).commit();
    }

    public static float getFontScale(Context c) {
        return FONT_SCALES[getFontSize(c)];
    }

    public static int getDefaultView(Context c) {
        return sp(c).getInt(KEY_VIEW, VIEW_LIST);
    }

    public static void setDefaultView(Context c, int view) {
        sp(c).edit().putInt(KEY_VIEW, view).apply();
    }

    public static int getDefaultSort(Context c) {
        return sp(c).getInt(KEY_SORT, CatalogState.SORT_TITLE_ASC);
    }

    public static void setDefaultSort(Context c, int sort) {
        sp(c).edit().putInt(KEY_SORT, sort).apply();
    }

    public static boolean isShowFeatured(Context c) {
        return sp(c).getBoolean(KEY_SHOW_FEATURED, true);
    }

    public static void setShowFeatured(Context c, boolean show) {
        sp(c).edit().putBoolean(KEY_SHOW_FEATURED, show).apply();
    }
}
