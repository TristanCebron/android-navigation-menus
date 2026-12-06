package com.example.usernavigationandworkingwithmenus;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;

import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.ui.CarouselAdapter;
import com.example.usernavigationandworkingwithmenus.ui.ContextMenuRecyclerView;
import com.example.usernavigationandworkingwithmenus.ui.ProductListFragment;
import com.example.usernavigationandworkingwithmenus.ui.ProductListHost;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.Formatters;
import com.example.usernavigationandworkingwithmenus.util.MenuHelper;
import com.example.usernavigationandworkingwithmenus.util.Prefs;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;
import com.example.usernavigationandworkingwithmenus.util.ProductVisuals;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

/**
 * Glavni zaslon (Parent Screen): navigacijski predal, vrtiljak priporočenih izdelkov,
 * gumbi kategorij in seznam vseh izdelkov z iskanjem, razvrščanjem in filtri.
 */
public class MainActivity extends BaseActivity
        implements NavigationView.OnNavigationItemSelectedListener, ProductListHost {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private NestedScrollView homeScroll;
    private View heroCard;
    private TextView heroStats;
    private View featuredSection;
    private View categoriesSection;
    private TextView allTitle;
    private TextView allCount;
    private TextView allFilters;
    private ContextMenuRecyclerView carousel;
    private CarouselAdapter carouselAdapter;
    private final View[] categoryCards = new View[Product.CATEGORY_COUNT];

    private String searchQuery = "";
    private final Runnable stateListener = this::refreshHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            searchQuery = savedInstanceState.getString("query", "");
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, false);

        // ----- Navigacijski predal (Navigation Drawer) -----
        drawerLayout = findViewById(R.id.drawer_layout);
        drawerLayout.setStatusBarBackgroundColor(ContextCompat.getColor(this, R.color.toolbar_bg));
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_home);

        // Ikona Hamburger Menu v naslovni vrstici
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        toggle.getDrawerArrowDrawable().setColor(Color.WHITE);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Gumb/gesta Back najprej zapre odprt predal
        OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                closeDrawer.setEnabled(false);
            }
        });

        // ----- Vsebina glavnega zaslona -----
        homeScroll = findViewById(R.id.home_scroll);
        heroCard = findViewById(R.id.hero_card);
        heroStats = findViewById(R.id.hero_stats);
        featuredSection = findViewById(R.id.featured_section);
        categoriesSection = findViewById(R.id.categories_section);
        allTitle = findViewById(R.id.all_title);
        allCount = findViewById(R.id.all_count);
        allFilters = findViewById(R.id.all_filters);

        // Vrtiljak priporočenih izdelkov (horizontalni RecyclerView)
        carousel = findViewById(R.id.carousel);
        carousel.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        carouselAdapter = new CarouselAdapter(p -> startActivity(DetailActivity.newIntent(this, p.id, false)));
        carousel.setAdapter(carouselAdapter);
        new LinearSnapHelper().attachToRecyclerView(carousel);
        registerForContextMenu(carousel);
        carousel.setLongClickable(false);

        // Gumbi kategorij (Descendant Navigation -> zavihki kategorij)
        int[] cardIds = {R.id.card_footwear, R.id.card_clothes, R.id.card_accessories};
        String[] names = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < cardIds.length; i++) {
            final int category = i;
            View card = findViewById(cardIds[i]);
            categoryCards[i] = card;
            ((TextView) card.findViewById(R.id.category_name)).setText(names[i]);
            View iconBox = card.findViewById(R.id.category_icon_box);
            iconBox.setBackground(ProductVisuals.gradient(this, ProductVisuals.categoryColor(i), 28f));
            ((ImageView) card.findViewById(R.id.category_icon)).setImageResource(ProductVisuals.categoryIcon(i));
            card.setOnClickListener(v -> openCategory(category));
        }

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(EditProductActivity.newIntent(this, -1, -1)));

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.all_products_container,
                            ProductListFragment.newInstance(ProductListFragment.MODE_ALL, -1, true))
                    .commit();
        }

        CatalogState.addListener(stateListener);
        refreshHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        navigationView.setCheckedItem(R.id.nav_home);
        refreshHome();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("query", searchQuery);
    }

    @Override
    protected void onDestroy() {
        CatalogState.removeListener(stateListener);
        super.onDestroy();
    }

    private void refreshHome() {
        ProductRepository repo = ProductRepository.get(this);
        boolean searching = !searchQuery.isEmpty();

        List<Product> featured = repo.getFeatured();
        carouselAdapter.submit(featured);

        heroStats.setText(getString(R.string.hero_stats,
                Formatters.productCount(this, repo.countAll()), repo.countFavorites()));

        for (int i = 0; i < categoryCards.length; i++) {
            ((TextView) categoryCards[i].findViewById(R.id.category_count))
                    .setText(Formatters.productCount(this, repo.countInCategory(i)));
        }

        heroCard.setVisibility(searching ? View.GONE : View.VISIBLE);
        categoriesSection.setVisibility(searching ? View.GONE : View.VISIBLE);
        featuredSection.setVisibility(!searching && Prefs.isShowFeatured(this) && !featured.isEmpty()
                ? View.VISIBLE : View.GONE);
        allTitle.setText(searching ? R.string.section_search_results : R.string.section_all_products);

        // Povzetek aktivnih filtrov
        StringBuilder filters = new StringBuilder();
        int cat = CatalogState.getFilterCategory();
        if (cat >= 0) {
            filters.append(getResources().getStringArray(R.array.categories)[cat]);
        }
        if (CatalogState.isFavoritesOnly()) {
            if (filters.length() > 0) filters.append(" · ");
            filters.append(getString(R.string.filter_favorites_only));
        }
        if (filters.length() > 0) {
            allFilters.setText(getString(R.string.active_filters, filters.toString()));
            allFilters.setVisibility(View.VISIBLE);
        } else {
            allFilters.setVisibility(View.GONE);
        }
    }

    private void openCategory(int category) {
        startActivity(CategoriesActivity.newIntent(this, category));
    }

    // ---------------- ProductListHost ----------------

    @Override
    public String getSearchQuery() {
        return searchQuery;
    }

    @Override
    public void onListCountChanged(int count) {
        if (allCount != null) allCount.setText(Formatters.productCount(this, count));
    }

    // ---------------- Meni z možnostmi (Options Menu) ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            if (!searchQuery.isEmpty()) {
                searchItem.expandActionView();
                searchView.setQuery(searchQuery, false);
            }
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchView.clearFocus();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    String q = newText == null ? "" : newText.trim();
                    if (!q.equals(searchQuery)) {
                        searchQuery = q;
                        CatalogState.notifyChanged();
                    }
                    return true;
                }
            });
        }
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                if (!searchQuery.isEmpty()) {
                    searchQuery = "";
                    CatalogState.notifyChanged();
                }
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuHelper.prepare(menu);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            startActivity(EditProductActivity.newIntent(this, -1, -1));
            return true;
        }
        if (MenuHelper.handle(this, item)) {
            if (item.getItemId() != R.id.action_settings && item.getItemId() != R.id.action_about) {
                homeScroll.post(() -> homeScroll.smoothScrollTo(0, findViewById(R.id.all_header).getTop()));
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------------- Navigacijski predal ----------------

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        boolean select = false;
        if (id == R.id.nav_home) {
            homeScroll.smoothScrollTo(0, 0);
            select = true;
        } else if (id == R.id.nav_footwear) {
            openCategory(Product.CAT_FOOTWEAR);
        } else if (id == R.id.nav_clothes) {
            openCategory(Product.CAT_CLOTHES);
        } else if (id == R.id.nav_accessories) {
            openCategory(Product.CAT_ACCESSORIES);
        } else if (id == R.id.nav_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_share) {
            ProductActions.shareApp(this);
        } else if (id == R.id.nav_about) {
            startActivity(new Intent(this, AboutActivity.class));
        }
        drawerLayout.closeDrawer(GravityCompat.START); // predal se samodejno zapre
        return select;
    }

    // ---------------- Kontekstni meni (vrtiljak) ----------------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v == carousel && menuInfo instanceof ContextMenuRecyclerView.RecyclerContextMenuInfo) {
            long id = ((ContextMenuRecyclerView.RecyclerContextMenuInfo) menuInfo).id;
            Product p = ProductRepository.get(this).getById(id);
            if (p != null) ProductActions.inflateContextMenu(this, menu, p);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getMenuInfo() instanceof ContextMenuRecyclerView.RecyclerContextMenuInfo) {
            ContextMenuRecyclerView.RecyclerContextMenuInfo info =
                    (ContextMenuRecyclerView.RecyclerContextMenuInfo) item.getMenuInfo();
            if (info.source == carousel) {
                return ProductActions.handleContextItem(this, item.getItemId(), info.id, null);
            }
        }
        // ostale (seznam vseh izdelkov) obravnava ProductListFragment
        return super.onContextItemSelected(item);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Nullable
    @Override
    public Intent getSupportParentActivityIntent() {
        return null; // glavni zaslon nima nadrejenega zaslona
    }
}
