package com.example.usernavigationandworkingwithmenus.util;

import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.example.usernavigationandworkingwithmenus.AboutActivity;
import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.SettingsActivity;

/**
 * Skupna logika menija z možnostmi (Options Menu): razvrščanje, filtri, seznam/mreža.
 */
public final class MenuHelper {

    private MenuHelper() {
    }

    public static void prepare(Menu menu) {
        MenuItem toggle = menu.findItem(R.id.action_toggle_view);
        if (toggle != null) {
            boolean grid = CatalogState.isGridMode();
            toggle.setIcon(grid ? R.drawable.ic_view_list : R.drawable.ic_view_grid);
            toggle.setTitle(grid ? R.string.action_show_list : R.string.action_show_grid);
        }
        MenuItem sort = menu.findItem(sortItemId(CatalogState.getSortMode()));
        if (sort != null) sort.setChecked(true);

        MenuItem cat = menu.findItem(filterItemId(CatalogState.getFilterCategory()));
        if (cat != null) cat.setChecked(true);

        MenuItem fav = menu.findItem(R.id.filter_favorites);
        if (fav != null) fav.setChecked(CatalogState.isFavoritesOnly());
    }

    public static boolean handle(AppCompatActivity activity, MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_toggle_view) {
            CatalogState.setGridMode(!CatalogState.isGridMode());
            activity.invalidateOptionsMenu();
            return true;
        }
        int sort = sortModeFor(id);
        if (sort >= 0) {
            CatalogState.setSortMode(sort);
            activity.invalidateOptionsMenu();
            return true;
        }
        if (id == R.id.filter_all) {
            CatalogState.setFilterCategory(-1);
            activity.invalidateOptionsMenu();
            return true;
        } else if (id == R.id.filter_footwear) {
            CatalogState.setFilterCategory(0);
            activity.invalidateOptionsMenu();
            return true;
        } else if (id == R.id.filter_clothes) {
            CatalogState.setFilterCategory(1);
            activity.invalidateOptionsMenu();
            return true;
        } else if (id == R.id.filter_accessories) {
            CatalogState.setFilterCategory(2);
            activity.invalidateOptionsMenu();
            return true;
        } else if (id == R.id.filter_favorites) {
            CatalogState.setFavoritesOnly(!CatalogState.isFavoritesOnly());
            activity.invalidateOptionsMenu();
            return true;
        } else if (id == R.id.action_settings) {
            activity.startActivity(new android.content.Intent(activity, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            activity.startActivity(new android.content.Intent(activity, AboutActivity.class));
            return true;
        }
        return false;
    }

    private static int sortModeFor(int itemId) {
        if (itemId == R.id.sort_title_asc) return CatalogState.SORT_TITLE_ASC;
        if (itemId == R.id.sort_title_desc) return CatalogState.SORT_TITLE_DESC;
        if (itemId == R.id.sort_price_asc) return CatalogState.SORT_PRICE_ASC;
        if (itemId == R.id.sort_price_desc) return CatalogState.SORT_PRICE_DESC;
        if (itemId == R.id.sort_rating) return CatalogState.SORT_RATING;
        if (itemId == R.id.sort_newest) return CatalogState.SORT_NEWEST;
        return -1;
    }

    private static int sortItemId(int mode) {
        if (mode == CatalogState.SORT_TITLE_DESC) return R.id.sort_title_desc;
        if (mode == CatalogState.SORT_PRICE_ASC) return R.id.sort_price_asc;
        if (mode == CatalogState.SORT_PRICE_DESC) return R.id.sort_price_desc;
        if (mode == CatalogState.SORT_RATING) return R.id.sort_rating;
        if (mode == CatalogState.SORT_NEWEST) return R.id.sort_newest;
        return R.id.sort_title_asc;
    }

    private static int filterItemId(int category) {
        if (category == 0) return R.id.filter_footwear;
        if (category == 1) return R.id.filter_clothes;
        if (category == 2) return R.id.filter_accessories;
        return R.id.filter_all;
    }
}
