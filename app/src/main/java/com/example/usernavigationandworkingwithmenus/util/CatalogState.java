package com.example.usernavigationandworkingwithmenus.util;

import android.content.Context;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Skupno stanje prikaza (razvrščanje, seznam/mreža, filtri) in obveščanje vseh prikazov,
 * da se osvežijo po dodajanju, urejanju, brisanju ali spremembi priljubljenih.
 */
public final class CatalogState {

    public static final int SORT_TITLE_ASC = 0;
    public static final int SORT_TITLE_DESC = 1;
    public static final int SORT_PRICE_ASC = 2;
    public static final int SORT_PRICE_DESC = 3;
    public static final int SORT_RATING = 4;
    public static final int SORT_NEWEST = 5;

    private static int sortMode = SORT_TITLE_ASC;
    private static boolean gridMode = false;
    private static int filterCategory = -1;
    private static boolean favoritesOnly = false;

    private static final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private CatalogState() {
    }

    public static void init(Context c) {
        sortMode = Prefs.getDefaultSort(c);
        gridMode = Prefs.getDefaultView(c) == Prefs.VIEW_GRID;
    }

    public static void addListener(Runnable r) {
        if (!listeners.contains(r)) listeners.add(r);
    }

    public static void removeListener(Runnable r) {
        listeners.remove(r);
    }

    /** Obvesti vse registrirane prikaze, da naj ponovno naložijo podatke. */
    public static void notifyChanged() {
        for (Runnable r : listeners) {
            r.run();
        }
    }

    public static int getSortMode() {
        return sortMode;
    }

    public static void setSortMode(int mode) {
        sortMode = mode;
        notifyChanged();
    }

    public static boolean isGridMode() {
        return gridMode;
    }

    public static void setGridMode(boolean grid) {
        gridMode = grid;
        notifyChanged();
    }

    public static int getFilterCategory() {
        return filterCategory;
    }

    public static void setFilterCategory(int category) {
        filterCategory = category;
        notifyChanged();
    }

    public static boolean isFavoritesOnly() {
        return favoritesOnly;
    }

    public static void setFavoritesOnly(boolean only) {
        favoritesOnly = only;
        notifyChanged();
    }
}
