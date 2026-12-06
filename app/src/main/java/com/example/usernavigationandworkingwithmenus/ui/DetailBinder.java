package com.example.usernavigationandworkingwithmenus.ui;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.util.Formatters;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;
import com.example.usernavigationandworkingwithmenus.util.ProductVisuals;
import com.google.android.material.button.MaterialButton;

/**
 * Napolni postavitev content_detail.xml s podatki izdelka. Uporablja se v DetailActivity
 * in v desnem podoknu na tablicah (Master/Detail Flow).
 */
public final class DetailBinder {

    private DetailBinder() {
    }

    public static void bind(View root, Product p) {
        Context c = root.getContext();
        String[] categories = c.getResources().getStringArray(R.array.categories);
        String[] types = c.getResources().getStringArray(R.array.product_types);
        String[] colors = c.getResources().getStringArray(R.array.product_colors);
        String[] genders = c.getResources().getStringArray(R.array.genders);

        ProductVisuals.bind(root.findViewById(R.id.detail_image_box),
                (ImageView) root.findViewById(R.id.detail_image), p, 24f);

        ((TextView) root.findViewById(R.id.detail_category)).setText(safe(categories, p.category));
        root.findViewById(R.id.detail_featured).setVisibility(p.featured ? View.VISIBLE : View.GONE);
        ((TextView) root.findViewById(R.id.detail_title)).setText(p.title);
        ((TextView) root.findViewById(R.id.detail_subtitle)).setText(p.brand);
        ((TextView) root.findViewById(R.id.detail_price)).setText(Formatters.price(p.price));
        ((RatingBar) root.findViewById(R.id.detail_rating)).setRating(p.rating);
        ((TextView) root.findViewById(R.id.detail_rating_text)).setText(Formatters.rating(p.rating));
        ((TextView) root.findViewById(R.id.detail_short)).setText(p.shortDescription);
        ((TextView) root.findViewById(R.id.detail_description)).setText(
                p.longDescription.isEmpty() ? p.shortDescription : p.longDescription);

        setRow(root, R.id.row_brand, R.string.label_brand, p.brand);
        setRow(root, R.id.row_category, R.string.label_category, safe(categories, p.category));
        setRow(root, R.id.row_type, R.string.label_type, safe(types, p.type));
        setRow(root, R.id.row_gender, R.string.label_gender, safe(genders, p.gender));
        setRow(root, R.id.row_color, R.string.label_color, safe(colors, p.colorIndex));
        setRow(root, R.id.row_rating, R.string.label_rating, Formatters.rating(p.rating));
        setRow(root, R.id.row_code, R.string.label_code, Formatters.code(p.id));
        setRow(root, R.id.row_added, R.string.label_added, Formatters.date(p.createdAt));

        MaterialButton fav = root.findViewById(R.id.btn_favorite);
        fav.setText(p.favorite ? R.string.action_unfavorite : R.string.action_favorite);
        fav.setIconResource(p.favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
    }

    /** Poveže gumbe na zaslonu s podrobnostmi z operacijami nad izdelkom. */
    public static void bindActions(Activity activity, View root, Product p) {
        root.findViewById(R.id.btn_favorite).setOnClickListener(v -> ProductActions.toggleFavorite(activity, p));
        root.findViewById(R.id.btn_edit).setOnClickListener(v -> ProductActions.openEditor(activity, p.id));
        root.findViewById(R.id.btn_share).setOnClickListener(v -> ProductActions.share(activity, p));
    }

    private static void setRow(View root, int rowId, int labelRes, String value) {
        View row = root.findViewById(rowId);
        ((TextView) row.findViewById(R.id.row_label)).setText(labelRes);
        ((TextView) row.findViewById(R.id.row_value)).setText(value);
    }

    private static String safe(String[] arr, int index) {
        return (index >= 0 && index < arr.length) ? arr[index] : "–";
    }
}
