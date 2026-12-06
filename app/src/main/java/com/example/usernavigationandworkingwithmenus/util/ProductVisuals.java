package com.example.usernavigationandworkingwithmenus.util;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;

import androidx.core.graphics.ColorUtils;

import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.data.Product;

/**
 * "Slike" izdelkov: barvni gradient + ikona vrste izdelka.
 */
public final class ProductVisuals {

    private ProductVisuals() {
    }

    /** Barve izdelkov – vrstni red se ujema z R.array.product_colors. */
    public static final int[] COLORS = {
            0xFF3F51B5, // indigo
            0xFFE91E63, // roza
            0xFF00897B, // turkizna
            0xFFF57C00, // oranžna
            0xFF795548, // rjava
            0xFF546E7A, // siva
            0xFF43A047, // zelena
            0xFFE53935, // rdeča
            0xFF8E24AA, // vijolična
            0xFF37474F, // grafitna
    };

    /** Ikone vrst – vrstni red se ujema z R.array.product_types. */
    public static int typeIcon(int type) {
        int[] icons = {
                R.drawable.ic_type_sneaker,
                R.drawable.ic_type_boot,
                R.drawable.ic_type_tshirt,
                R.drawable.ic_type_jacket,
                R.drawable.ic_type_pants,
                R.drawable.ic_type_watch,
                R.drawable.ic_type_bag,
                R.drawable.ic_type_beanie,
                R.drawable.ic_type_glasses,
        };
        return (type >= 0 && type < icons.length) ? icons[type] : icons[0];
    }

    public static int categoryIcon(int category) {
        if (category == Product.CAT_CLOTHES) return R.drawable.ic_type_tshirt;
        if (category == Product.CAT_ACCESSORIES) return R.drawable.ic_type_watch;
        return R.drawable.ic_type_sneaker;
    }

    public static int categoryColor(int category) {
        if (category == Product.CAT_CLOTHES) return COLORS[2];
        if (category == Product.CAT_ACCESSORIES) return COLORS[3];
        return COLORS[0];
    }

    public static int color(int colorIndex) {
        return (colorIndex >= 0 && colorIndex < COLORS.length) ? COLORS[colorIndex] : COLORS[0];
    }

    public static GradientDrawable gradient(Context c, int color, float radiusDp) {
        int light = ColorUtils.blendARGB(color, Color.WHITE, 0.30f);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{light, color});
        gd.setCornerRadius(radiusDp * c.getResources().getDisplayMetrics().density);
        return gd;
    }

    public static void bind(View box, ImageView icon, int colorIndex, int type, float radiusDp) {
        box.setBackground(gradient(box.getContext(), color(colorIndex), radiusDp));
        icon.setImageResource(typeIcon(type));
    }

    public static void bind(View box, ImageView icon, Product p, float radiusDp) {
        bind(box, icon, p.colorIndex, p.type, radiusDp);
    }
}
