package com.example.usernavigationandworkingwithmenus;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.Prefs;
import com.example.usernavigationandworkingwithmenus.util.WindowInsetsHelper;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * Nastavitve (SharedPreferences): tema, velikost pisave, privzeti prikaz, privzeto razvrščanje,
 * prikaz priporočenih izdelkov in ponastavitev podatkov.
 */
public class SettingsActivity extends BaseActivity {

    private View rowTheme, rowFont, rowView, rowSort, rowFeatured, rowReset;
    private MaterialSwitch featuredSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, true);
        WindowInsetsHelper.apply(findViewById(R.id.coordinator), findViewById(R.id.app_bar));

        rowTheme = findViewById(R.id.row_theme);
        rowFont = findViewById(R.id.row_font);
        rowView = findViewById(R.id.row_default_view);
        rowSort = findViewById(R.id.row_default_sort);
        rowFeatured = findViewById(R.id.row_show_featured);
        rowReset = findViewById(R.id.row_reset);
        featuredSwitch = rowFeatured.findViewById(R.id.setting_switch);

        rowTheme.setOnClickListener(v -> chooseOption(R.string.setting_theme, R.array.theme_options,
                Prefs.getTheme(this), which -> {
                    Prefs.setTheme(this, which);
                    Prefs.applyTheme(which); // aktivnosti se samodejno ponovno ustvarijo
                    refresh();
                }));

        rowFont.setOnClickListener(v -> chooseOption(R.string.setting_font, R.array.font_options,
                Prefs.getFontSize(this), which -> {
                    Prefs.setFontSize(this, which);
                    recreate(); // ostale aktivnosti se osvežijo ob vrnitvi (BaseActivity.onResume)
                }));

        rowView.setOnClickListener(v -> chooseOption(R.string.setting_default_view, R.array.view_options,
                Prefs.getDefaultView(this), which -> {
                    Prefs.setDefaultView(this, which);
                    CatalogState.setGridMode(which == Prefs.VIEW_GRID);
                    refresh();
                    saved();
                }));

        rowSort.setOnClickListener(v -> chooseOption(R.string.setting_default_sort, R.array.sort_options,
                Prefs.getDefaultSort(this), which -> {
                    Prefs.setDefaultSort(this, which);
                    CatalogState.setSortMode(which);
                    refresh();
                    saved();
                }));

        rowFeatured.setOnClickListener(v -> featuredSwitch.toggle());
        featuredSwitch.setOnCheckedChangeListener((button, checked) -> {
            if (checked != Prefs.isShowFeatured(this)) {
                Prefs.setShowFeatured(this, checked);
                CatalogState.notifyChanged();
                refresh();
                saved();
            }
        });

        rowReset.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setPositiveButton(R.string.action_reset, (d, w) -> {
                    ProductRepository.get(this).resetToDefaults();
                    CatalogState.notifyChanged();
                    Toast.makeText(this, R.string.msg_reset_done, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show());

        refresh();
    }

    private void refresh() {
        String[] themes = getResources().getStringArray(R.array.theme_options);
        String[] fonts = getResources().getStringArray(R.array.font_options);
        String[] views = getResources().getStringArray(R.array.view_options);
        String[] sorts = getResources().getStringArray(R.array.sort_options);

        setRow(rowTheme, R.string.setting_theme, themes[Prefs.getTheme(this)]);
        setRow(rowFont, R.string.setting_font, fonts[Prefs.getFontSize(this)]);
        setRow(rowView, R.string.setting_default_view, views[Prefs.getDefaultView(this)]);
        setRow(rowSort, R.string.setting_default_sort, sorts[Prefs.getDefaultSort(this)]);
        boolean show = Prefs.isShowFeatured(this);
        setRow(rowFeatured, R.string.setting_show_featured,
                getString(show ? R.string.setting_show_featured_on : R.string.setting_show_featured_off));
        featuredSwitch.setChecked(show);
        setRow(rowReset, R.string.setting_reset, getString(R.string.setting_reset_summary));
    }

    private void setRow(View row, int titleRes, String summary) {
        ((TextView) row.findViewById(R.id.setting_title)).setText(titleRes);
        ((TextView) row.findViewById(R.id.setting_summary)).setText(summary);
    }

    private void saved() {
        Toast.makeText(this, R.string.msg_setting_saved, Toast.LENGTH_SHORT).show();
    }

    private interface OnChoice {
        void onChoice(int which);
    }

    private void chooseOption(int titleRes, int arrayRes, int current, OnChoice onChoice) {
        new AlertDialog.Builder(this)
                .setTitle(titleRes)
                .setSingleChoiceItems(arrayRes, current, (dialog, which) -> {
                    dialog.dismiss();
                    if (which != current) onChoice.onChoice(which);
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
