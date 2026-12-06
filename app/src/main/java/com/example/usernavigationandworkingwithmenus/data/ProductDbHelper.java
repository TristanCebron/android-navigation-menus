package com.example.usernavigationandworkingwithmenus.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * SQLite podatkovna zbirka izdelkov. Začetni podatki se vstavijo samo ob prvi inicializaciji
 * (v metodi onCreate, ki se pokliče le, ko zbirka še ne obstaja).
 */
public class ProductDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "modni_katalog.db";
    private static final int DB_VERSION = 1;

    static final String TABLE = "products";
    static final String COL_ID = "_id";
    static final String COL_TITLE = "title";
    static final String COL_BRAND = "brand";
    static final String COL_SHORT = "short_desc";
    static final String COL_LONG = "long_desc";
    static final String COL_CATEGORY = "category";
    static final String COL_TYPE = "type";
    static final String COL_COLOR = "color";
    static final String COL_GENDER = "gender";
    static final String COL_PRICE = "price";
    static final String COL_RATING = "rating";
    static final String COL_FAVORITE = "favorite";
    static final String COL_FEATURED = "featured";
    static final String COL_CREATED = "created_at";

    private static final String SQL_CREATE = "CREATE TABLE " + TABLE + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_TITLE + " TEXT NOT NULL, "
            + COL_BRAND + " TEXT, "
            + COL_SHORT + " TEXT, "
            + COL_LONG + " TEXT, "
            + COL_CATEGORY + " INTEGER NOT NULL, "
            + COL_TYPE + " INTEGER NOT NULL DEFAULT 0, "
            + COL_COLOR + " INTEGER NOT NULL DEFAULT 0, "
            + COL_GENDER + " INTEGER NOT NULL DEFAULT 2, "
            + COL_PRICE + " REAL NOT NULL DEFAULT 0, "
            + COL_RATING + " REAL NOT NULL DEFAULT 0, "
            + COL_FAVORITE + " INTEGER NOT NULL DEFAULT 0, "
            + COL_FEATURED + " INTEGER NOT NULL DEFAULT 0, "
            + COL_CREATED + " INTEGER NOT NULL DEFAULT 0)";

    public ProductDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
        SeedData.insertAll(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    static ContentValues toValues(Product p) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, p.title);
        v.put(COL_BRAND, p.brand);
        v.put(COL_SHORT, p.shortDescription);
        v.put(COL_LONG, p.longDescription);
        v.put(COL_CATEGORY, p.category);
        v.put(COL_TYPE, p.type);
        v.put(COL_COLOR, p.colorIndex);
        v.put(COL_GENDER, p.gender);
        v.put(COL_PRICE, p.price);
        v.put(COL_RATING, p.rating);
        v.put(COL_FAVORITE, p.favorite ? 1 : 0);
        v.put(COL_FEATURED, p.featured ? 1 : 0);
        v.put(COL_CREATED, p.createdAt);
        return v;
    }

    static Product fromCursor(Cursor c) {
        Product p = new Product();
        p.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        p.title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
        p.brand = nonNull(c.getString(c.getColumnIndexOrThrow(COL_BRAND)));
        p.shortDescription = nonNull(c.getString(c.getColumnIndexOrThrow(COL_SHORT)));
        p.longDescription = nonNull(c.getString(c.getColumnIndexOrThrow(COL_LONG)));
        p.category = c.getInt(c.getColumnIndexOrThrow(COL_CATEGORY));
        p.type = c.getInt(c.getColumnIndexOrThrow(COL_TYPE));
        p.colorIndex = c.getInt(c.getColumnIndexOrThrow(COL_COLOR));
        p.gender = c.getInt(c.getColumnIndexOrThrow(COL_GENDER));
        p.price = c.getDouble(c.getColumnIndexOrThrow(COL_PRICE));
        p.rating = c.getFloat(c.getColumnIndexOrThrow(COL_RATING));
        p.favorite = c.getInt(c.getColumnIndexOrThrow(COL_FAVORITE)) == 1;
        p.featured = c.getInt(c.getColumnIndexOrThrow(COL_FEATURED)) == 1;
        p.createdAt = c.getLong(c.getColumnIndexOrThrow(COL_CREATED));
        return p;
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
