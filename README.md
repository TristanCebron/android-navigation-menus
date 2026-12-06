# Fashion Catalog – User Navigation and Working with Menus

An Android application (Java, Material 3) developed for **Mobile Application Development – Assignment 8**.
The application is a fashion product catalog divided into three categories: **Footwear**, **Clothing**, and **Accessories**.
It demonstrates Android navigation patterns (Back, Up/Ancestral, Descendant, and Lateral Navigation), along with a navigation drawer, tabs, lists, a context menu, and an options menu.

Author: **Tristan Cebron** · School Centre Nova Gorica

## Screenshots

| Main Screen | Navigation Drawer | Categories (Tabs) |
|:---:|:---:|:---:|
| ![Main Screen](docs/screenshots/01_glavni_zaslon.png) | ![Navigation Drawer](docs/screenshots/02_navigacijski_predal.png) | ![Tabs](docs/screenshots/03_kategorije_zavihki.png) |

| Grid View | Context Menu | Product Details |
|:---:|:---:|:---:|
| ![Grid View](docs/screenshots/04_mrezni_prikaz.png) | ![Context Menu](docs/screenshots/05_kontekstni_meni.png) | ![Product Details](docs/screenshots/06_podrobnosti.png) |

| Add/Edit Form | Options Menu | Settings |
|:---:|:---:|:---:|
| ![Add/Edit Form](docs/screenshots/07_obrazec.png) | ![Options Menu](docs/screenshots/08_meni_z_moznostmi.png) | ![Settings](docs/screenshots/09_nastavitve.png) |

| Dark Theme | App Icon |
|:---:|:---:|
| ![Dark Theme](docs/screenshots/10_temna_tema.png) | ![App Icon](docs/screenshots/11_ikona.png) |

## Features

- **Main Screen (Parent Screen)** – application name and description, a carousel of six recommended products, category buttons, and a list of all products.
- **Navigation Drawer** (`DrawerLayout` + `NavigationView`) – opens using the hamburger icon (☰) or by swiping from the left edge. Includes a header with a logo (`nav_header_main.xml`) and menu items for Home, Footwear, Clothing, Accessories, Favorites, Settings, Share App, and About (`drawer_menu.xml`). The drawer closes automatically after a selection.
- **Product Categories** – `TabLayout`, `ViewPager2`, `FragmentStateAdapter`, and `TabLayoutMediator`. Each tab has its own fragment. Switching tabs by tapping or swiping (Lateral Navigation) does not add entries to the activity back stack.
- **List and Grid Views** – `RecyclerView` with `LinearLayoutManager` or `GridLayoutManager`, with switching available through the menu.
- **Product Details** – `DetailActivity` receives the product ID through an `Intent` and displays a longer description in a `ScrollView`, along with additional information.
- **Up Navigation** – parent activities are defined using `android:parentActivityName` in `AndroidManifest.xml` (Product Details → Categories (correct tab) → Main Screen).
- **Context Menu** (`context_menu.xml`) – opened by long-pressing an item in the list, grid, carousel, or details screen. Includes Edit, Share, Delete, Favorite, and Copy. A custom `ContextMenuRecyclerView` ensures that operations are performed on the correct item.
- **Options Menu** (`menu_main.xml`) – search (`SearchView`), add products, switch between list and grid views using toolbar icons, sort by name (A–Z / Z–A), price, rating, or newest first, filter by category and favorites, and access Settings and About through the overflow menu.
- **CRUD Operations** – add products using the FAB, edit products through a pre-filled form with required-field validation, delete products with a confirmation `AlertDialog`, share products using `Intent.ACTION_SEND`, and copy information using `ClipboardManager`.
- **Favorites** – add or remove favorite products with an Undo option and browse them in a separate list.
- **Settings** (`SharedPreferences`) – system/light/dark theme, font size, default display mode, default sorting, carousel visibility, and data reset.
- **Persistent Storage** – SQLite (`SQLiteOpenHelper`); the initial dataset of 18 products is inserted only during the first initialization.
- **Tablet Support (sw600dp)** – Master/Detail layout with the product list and details displayed side by side.
- **Custom App Icon** – an adaptive vector icon featuring a shopping bag with a heart.

## Screen Hierarchy

```mermaid
flowchart LR
    M[MainActivity<br/>Main Screen] -->|Descendant| C[CategoriesActivity<br/>Footwear / Clothing / Accessories]
    C <-->|Lateral - Tabs| C
    C -->|Descendant| D[DetailActivity<br/>Product Details]
    M -->|Carousel| D
    D -.->|Up| C
    C -.->|Up| M
    M --> F[FavoritesActivity]
    M --> E[EditProductActivity]
    M --> S[SettingsActivity]
    M --> A[AboutActivity]
```

## Project Structure

```text
app/src/main/java/.../
├── MainActivity.java          # Drawer, carousel, categories, all products, Options Menu
├── CategoriesActivity.java    # TabLayout + ViewPager2 (+ Master/Detail on tablets)
├── DetailActivity.java        # Product details, Up Navigation, Context Menu
├── EditProductActivity.java   # Add/edit product form
├── FavoritesActivity.java     # Favorite products list
├── SettingsActivity.java      # Application settings
├── AboutActivity.java         # About the application
├── data/                      # Product, ProductDbHelper (SQLite), ProductRepository, SeedData
├── ui/                        # ProductListFragment, adapters, ContextMenuRecyclerView, DetailBinder
└── util/                      # Prefs, CatalogState, ProductActions, MenuHelper, ...
app/src/main/res/
├── layout/   activity_main.xml, app_bar_main.xml, content_main.xml, nav_header_main.xml, ...
├── menu/     drawer_menu.xml, menu_main.xml, menu_list.xml, menu_detail.xml, context_menu.xml
└── values/   strings.xml (all text resources), colors.xml, themes.xml
```

## Running the Application and Installing the APK

1. Open the project in Android Studio and wait for Gradle synchronization to finish.
2. Select **Build → Build App Bundle(s) / APK(s) → Build APK(s)** (the exact menu wording may vary by Android Studio version).
3. The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
4. Transfer the APK to your phone using USB or cloud storage and install it, allowing installation from the relevant unknown source if necessary. Alternatively, connect the phone with USB debugging enabled and click **Run** in Android Studio.

Requirements: Android 9.0 (API 28) or later.
