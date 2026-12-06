package com.example.usernavigationandworkingwithmenus.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.example.usernavigationandworkingwithmenus.util.CatalogState;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Enotna točka dostopa do podatkov (CRUD nad tabelo izdelkov).
 */
public final class ProductRepository {

    private static ProductRepository instance;

    private final ProductDbHelper helper;
    private final Locale locale = Locale.forLanguageTag("sl-SI");

    private ProductRepository(Context context) {
        helper = new ProductDbHelper(context.getApplicationContext());
    }

    public static synchronized ProductRepository get(Context context) {
        if (instance == null) {
            instance = new ProductRepository(context);
        }
        return instance;
    }

    // ---------- READ ----------

    /**
     * Vrne izdelke glede na filter.
     *
     * @param category      kategorija ali -1 za vse
     * @param favoritesOnly samo priljubljeni
     * @param query         iskalni niz (naslov, opis, znamka) ali prazen niz
     * @param sortMode      način razvrščanja (CatalogState.SORT_*)
     */
    public List<Product> getProducts(int category, boolean favoritesOnly, @Nullable String query, int sortMode) {
        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();
        if (category >= 0) {
            where.append(ProductDbHelper.COL_CATEGORY).append(" = ?");
            args.add(String.valueOf(category));
        }
        if (favoritesOnly) {
            if (where.length() > 0) where.append(" AND ");
            where.append(ProductDbHelper.COL_FAVORITE).append(" = 1");
        }
        List<Product> result = queryList(where.length() == 0 ? null : where.toString(),
                args.toArray(new String[0]));

        String q = query == null ? "" : query.trim().toLowerCase(locale);
        if (!q.isEmpty()) {
            List<Product> filtered = new ArrayList<>();
            for (Product p : result) {
                if (contains(p.title, q) || contains(p.shortDescription, q)
                        || contains(p.longDescription, q) || contains(p.brand, q)) {
                    filtered.add(p);
                }
            }
            result = filtered;
        }
        sort(result, sortMode);
        return result;
    }

    public List<Product> getFeatured() {
        List<Product> list = queryList(ProductDbHelper.COL_FEATURED + " = 1", new String[0]);
        Collections.sort(list, (a, b) -> Float.compare(b.rating, a.rating));
        return list;
    }

    @Nullable
    public Product getById(long id) {
        List<Product> list = queryList(ProductDbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public int countAll() {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), ProductDbHelper.TABLE);
    }

    public int countInCategory(int category) {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), ProductDbHelper.TABLE,
                ProductDbHelper.COL_CATEGORY + " = ?", new String[]{String.valueOf(category)});
    }

    public int countFavorites() {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), ProductDbHelper.TABLE,
                ProductDbHelper.COL_FAVORITE + " = 1");
    }

    // ---------- CREATE / UPDATE / DELETE ----------

    public long insert(Product p) {
        if (p.createdAt == 0) p.createdAt = System.currentTimeMillis();
        long id = helper.getWritableDatabase().insert(ProductDbHelper.TABLE, null, ProductDbHelper.toValues(p));
        p.id = id;
        return id;
    }

    public boolean update(Product p) {
        return helper.getWritableDatabase().update(ProductDbHelper.TABLE, ProductDbHelper.toValues(p),
                ProductDbHelper.COL_ID + " = ?", new String[]{String.valueOf(p.id)}) > 0;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(ProductDbHelper.TABLE,
                ProductDbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public void setFavorite(long id, boolean favorite) {
        ContentValues v = new ContentValues();
        v.put(ProductDbHelper.COL_FAVORITE, favorite ? 1 : 0);
        helper.getWritableDatabase().update(ProductDbHelper.TABLE, v,
                ProductDbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /** Pobriše vse podatke in ponovno vstavi začetni katalog. */
    public void resetToDefaults() {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(ProductDbHelper.TABLE, null, null);
            SeedData.insertAll(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ---------- pomožne metode ----------

    private List<Product> queryList(@Nullable String selection, String[] args) {
        List<Product> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query(ProductDbHelper.TABLE, null, selection,
                args.length == 0 ? null : args, null, null, null)) {
            while (c.moveToNext()) {
                list.add(ProductDbHelper.fromCursor(c));
            }
        }
        return list;
    }

    private boolean contains(String text, String q) {
        return text != null && text.toLowerCase(locale).contains(q);
    }

    private void sort(List<Product> list, int sortMode) {
        final Collator collator = Collator.getInstance(locale);
        Comparator<Product> byTitle = (a, b) -> collator.compare(a.title, b.title);
        Comparator<Product> cmp;
        if (sortMode == CatalogState.SORT_TITLE_DESC) {
            cmp = Collections.reverseOrder(byTitle);
        } else if (sortMode == CatalogState.SORT_PRICE_ASC) {
            cmp = (a, b) -> Double.compare(a.price, b.price);
        } else if (sortMode == CatalogState.SORT_PRICE_DESC) {
            cmp = (a, b) -> Double.compare(b.price, a.price);
        } else if (sortMode == CatalogState.SORT_RATING) {
            cmp = (a, b) -> Float.compare(b.rating, a.rating);
        } else if (sortMode == CatalogState.SORT_NEWEST) {
            cmp = (a, b) -> Long.compare(b.createdAt, a.createdAt);
        } else {
            cmp = byTitle;
        }
        Collections.sort(list, cmp);
    }
}
