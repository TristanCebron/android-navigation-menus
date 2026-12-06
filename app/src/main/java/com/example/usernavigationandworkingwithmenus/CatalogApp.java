package com.example.usernavigationandworkingwithmenus;

import android.app.Application;

import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.Prefs;

public class CatalogApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyTheme(Prefs.getTheme(this));
        CatalogState.init(this);
    }
}
