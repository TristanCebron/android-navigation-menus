package com.example.usernavigationandworkingwithmenus.data;

/**
 * Model izdelka v katalogu.
 */
public class Product {

    public static final int CAT_FOOTWEAR = 0;
    public static final int CAT_CLOTHES = 1;
    public static final int CAT_ACCESSORIES = 2;
    public static final int CATEGORY_COUNT = 3;

    public static final int GENDER_MEN = 0;
    public static final int GENDER_WOMEN = 1;
    public static final int GENDER_UNISEX = 2;

    // Vrste izdelkov (določajo sličico)
    public static final int TYPE_SNEAKER = 0;
    public static final int TYPE_BOOT = 1;
    public static final int TYPE_TSHIRT = 2;
    public static final int TYPE_JACKET = 3;
    public static final int TYPE_PANTS = 4;
    public static final int TYPE_WATCH = 5;
    public static final int TYPE_BAG = 6;
    public static final int TYPE_BEANIE = 7;
    public static final int TYPE_GLASSES = 8;

    public long id;
    public String title = "";
    public String brand = "";
    public String shortDescription = "";
    public String longDescription = "";
    public int category;
    public int type;
    public int colorIndex;
    public int gender = GENDER_UNISEX;
    public double price;
    public float rating;
    public boolean favorite;
    public boolean featured;
    public long createdAt;

    public Product() {
    }

    public Product(String title, String brand, int category, int type, int colorIndex, int gender,
                   double price, float rating, boolean featured,
                   String shortDescription, String longDescription) {
        this.title = title;
        this.brand = brand;
        this.category = category;
        this.type = type;
        this.colorIndex = colorIndex;
        this.gender = gender;
        this.price = price;
        this.rating = rating;
        this.featured = featured;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
    }
}
