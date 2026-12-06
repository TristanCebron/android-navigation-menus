package com.example.usernavigationandworkingwithmenus;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.usernavigationandworkingwithmenus.util.Prefs;

/**
 * Skupna osnova vseh aktivnosti: velikost pisave iz nastavitev, edge-to-edge, Toolbar.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private float appliedFontScale;

    @Override
    protected void attachBaseContext(Context newBase) {
        // Nastavitev "Velikost pisave" dejansko spremeni velikost besedila v aplikaciji.
        Configuration config = new Configuration(newBase.getResources().getConfiguration());
        config.fontScale = config.fontScale * Prefs.getFontScale(newBase);
        super.attachBaseContext(newBase.createConfigurationContext(config));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT));
        appliedFontScale = Prefs.getFontScale(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Prefs.getFontScale(this) != appliedFontScale) {
            recreate();
        }
    }

    /** Nastavi Toolbar kot naslovno vrstico; showUp prikaže puščico Up. */
    protected void setupToolbar(Toolbar toolbar, boolean showUp) {
        setSupportActionBar(toolbar);
        ActionBar ab = getSupportActionBar();
        if (ab != null && showUp) {
            ab.setDisplayHomeAsUpEnabled(true);
        }
    }
}
