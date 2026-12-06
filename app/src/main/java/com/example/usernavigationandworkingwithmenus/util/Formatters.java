package com.example.usernavigationandworkingwithmenus.util;

import android.content.Context;

import com.example.usernavigationandworkingwithmenus.R;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class Formatters {

    private static final Locale SL = Locale.forLanguageTag("sl-SI");

    private Formatters() {
    }

    public static String price(double value) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(SL);
        return nf.format(value);
    }

    public static String rating(float value) {
        return String.format(SL, "%.1f / 5", value);
    }

    public static String date(long millis) {
        DateFormat df = new SimpleDateFormat("d. M. yyyy", SL);
        return df.format(new Date(millis));
    }

    public static String code(long id) {
        return String.format(SL, "MK-%04d", id);
    }

    /** Slovenska dvojina in množina: 1 izdelek, 2 izdelka, 3 izdelki, 5 izdelkov. */
    public static String productCount(Context c, int n) {
        int mod = Math.abs(n) % 100;
        int res;
        if (mod == 1) {
            res = R.string.count_product_one;
        } else if (mod == 2) {
            res = R.string.count_product_two;
        } else if (mod == 3 || mod == 4) {
            res = R.string.count_product_few;
        } else {
            res = R.string.count_product_many;
        }
        return c.getString(res, n);
    }
}
