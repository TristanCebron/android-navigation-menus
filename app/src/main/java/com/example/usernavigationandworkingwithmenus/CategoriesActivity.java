package com.example.usernavigationandworkingwithmenus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.ui.CategoriesPagerAdapter;
import com.example.usernavigationandworkingwithmenus.ui.ContextMenuRecyclerView;
import com.example.usernavigationandworkingwithmenus.ui.DetailBinder;
import com.example.usernavigationandworkingwithmenus.ui.ProductListHost;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.MenuHelper;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;
import com.example.usernavigationandworkingwithmenus.util.WindowInsetsHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Kategorije izdelkov: TabLayout + ViewPager2 (Lateral Navigation med zavihki
 * Obutev / Oblačila / Dodatki). Na tablicah je desno še podokno s podrobnostmi (Master/Detail).
 */
public class CategoriesActivity extends BaseActivity implements ProductListHost {

    public static final String EXTRA_TAB = "extra_tab";

    private ViewPager2 viewPager;
    private String searchQuery = "";

    // Tablica: podokno s podrobnostmi (null na telefonu)
    @Nullable
    private View detailPane;
    private View detailScroll;
    private View detailContent;
    private TextView detailPlaceholder;
    private long inlineProductId = -1;
    private final Runnable stateListener = this::refreshInlineDetail;

    public static Intent newIntent(Context context, int tab) {
        return new Intent(context, CategoriesActivity.class).putExtra(EXTRA_TAB, tab);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, true); // puščica Up -> MainActivity (parentActivityName)
        WindowInsetsHelper.apply(findViewById(R.id.coordinator), findViewById(R.id.app_bar));

        if (savedInstanceState != null) {
            searchQuery = savedInstanceState.getString("query", "");
            inlineProductId = savedInstanceState.getLong("inline_id", -1);
        }

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(new CategoriesPagerAdapter(this));

        // TabLayoutMediator poveže zavihke s fragmenti v ViewPager2 (klik + poteg)
        String[] names = getResources().getStringArray(R.array.categories);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> tab.setText(names[position])).attach();

        if (savedInstanceState == null) {
            viewPager.setCurrentItem(clampTab(getIntent().getIntExtra(EXTRA_TAB, 0)), false);
        }

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v ->
                startActivity(EditProductActivity.newIntent(this, -1, viewPager.getCurrentItem())));

        // Master/Detail na tablici
        detailPane = findViewById(R.id.detail_pane);
        if (detailPane != null) {
            detailScroll = findViewById(R.id.detail_scroll);
            detailContent = findViewById(R.id.detail_content);
            detailPlaceholder = findViewById(R.id.detail_placeholder);
            registerForContextMenu(detailContent);
            CatalogState.addListener(stateListener);
            refreshInlineDetail();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("query", searchQuery);
        outState.putLong("inline_id", inlineProductId);
    }

    @Override
    protected void onDestroy() {
        CatalogState.removeListener(stateListener);
        super.onDestroy();
    }

    /** Klic ob navigaciji Up iz DetailActivity (launchMode singleTop) – odpre ustrezen zavihek. */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.hasExtra(EXTRA_TAB)) {
            viewPager.setCurrentItem(clampTab(intent.getIntExtra(EXTRA_TAB, 0)), true);
        }
    }

    private int clampTab(int tab) {
        return Math.max(0, Math.min(Product.CATEGORY_COUNT - 1, tab));
    }

    // ---------------- ProductListHost ----------------

    @Override
    public String getSearchQuery() {
        return searchQuery;
    }

    @Override
    public boolean onProductSelected(long productId) {
        if (detailPane == null) return false; // telefon: odpre se DetailActivity
        inlineProductId = productId;
        refreshInlineDetail();
        return true;
    }

    private void refreshInlineDetail() {
        if (detailPane == null) return;
        Product p = inlineProductId > 0 ? ProductRepository.get(this).getById(inlineProductId) : null;
        if (p == null) {
            inlineProductId = -1;
            detailScroll.setVisibility(View.GONE);
            detailPlaceholder.setVisibility(View.VISIBLE);
            return;
        }
        detailPlaceholder.setVisibility(View.GONE);
        detailScroll.setVisibility(View.VISIBLE);
        DetailBinder.bind(detailContent, p);
        DetailBinder.bindActions(this, detailContent, p);
    }

    // ---------------- Meni z možnostmi ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_list, menu);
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
        if (MenuHelper.handle(this, item)) return true;
        return super.onOptionsItemSelected(item);
    }

    // ---------------- Kontekstni meni podokna s podrobnostmi (tablica) ----------------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v == detailContent && inlineProductId > 0) {
            Product p = ProductRepository.get(this).getById(inlineProductId);
            if (p != null) ProductActions.inflateContextMenu(this, menu, p);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!(item.getMenuInfo() instanceof ContextMenuRecyclerView.RecyclerContextMenuInfo)
                && detailPane != null && inlineProductId > 0) {
            return ProductActions.handleContextItem(this, item.getItemId(), inlineProductId, null);
        }
        // meniji elementov seznama -> ProductListFragment
        return super.onContextItemSelected(item);
    }
}
