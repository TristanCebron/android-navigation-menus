package com.example.usernavigationandworkingwithmenus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.TaskStackBuilder;

import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.ui.DetailBinder;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;
import com.example.usernavigationandworkingwithmenus.util.WindowInsetsHelper;

/**
 * Podrobnosti izdelka (Section Sibling). Podatki se prenesejo z Intentom (ID izdelka),
 * daljša vsebina je v ScrollView.
 */
public class DetailActivity extends BaseActivity {

    private static final String EXTRA_ID = "extra_product_id";
    private static final String EXTRA_FROM_CATEGORIES = "extra_from_categories";

    private long productId;
    private boolean fromCategories;
    @Nullable
    private Product product;
    private View content;
    private final Runnable stateListener = this::load;

    public static Intent newIntent(Context context, long productId, boolean fromCategories) {
        return new Intent(context, DetailActivity.class)
                .putExtra(EXTRA_ID, productId)
                .putExtra(EXTRA_FROM_CATEGORIES, fromCategories);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, true);
        WindowInsetsHelper.apply(findViewById(R.id.coordinator), findViewById(R.id.app_bar));

        productId = getIntent().getLongExtra(EXTRA_ID, -1);
        fromCategories = getIntent().getBooleanExtra(EXTRA_FROM_CATEGORIES, false);
        content = findViewById(R.id.detail_content);

        // Kontekstni meni tudi na zaslonu s podrobnostmi (dolg dotik na vsebino)
        registerForContextMenu(content);

        CatalogState.addListener(stateListener);
        load();
    }

    @Override
    protected void onDestroy() {
        CatalogState.removeListener(stateListener);
        super.onDestroy();
    }

    private void load() {
        product = ProductRepository.get(this).getById(productId);
        if (product == null) {
            finish(); // izdelek je bil izbrisan
            return;
        }
        String[] categories = getResources().getStringArray(R.array.categories);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(product.title);
            getSupportActionBar().setSubtitle(categories[Math.max(0, Math.min(categories.length - 1, product.category))]);
        }
        DetailBinder.bind(content, product);
        DetailBinder.bindActions(this, content, product);
        invalidateOptionsMenu();
    }

    // ---------------- Meni z možnostmi ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem fav = menu.findItem(R.id.detail_favorite);
        if (fav != null && product != null) {
            fav.setIcon(product.favorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            fav.setTitle(product.favorite ? R.string.action_unfavorite : R.string.action_favorite);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (product == null) return super.onOptionsItemSelected(item);
        int id = item.getItemId();
        if (id == R.id.detail_favorite) {
            ProductActions.toggleFavorite(this, product);
            return true;
        } else if (id == R.id.detail_share) {
            ProductActions.share(this, product);
            return true;
        } else if (id == R.id.detail_edit) {
            ProductActions.openEditor(this, product.id);
            return true;
        } else if (id == R.id.detail_copy) {
            ProductActions.copy(this, product);
            return true;
        } else if (id == R.id.detail_delete) {
            ProductActions.confirmDelete(this, product, this::finish);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------------- Kontekstni meni ----------------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (product != null) ProductActions.inflateContextMenu(this, menu, product);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (product != null && ProductActions.handleContextItem(this, item.getItemId(), product.id, this::finish)) {
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ---------------- Navigacija Up (Ancestral Navigation) ----------------

    /** Nadrejena aktivnost je CategoriesActivity (AndroidManifest: parentActivityName); odpre se zavihek kategorije. */
    @Nullable
    @Override
    public Intent getSupportParentActivityIntent() {
        Intent up = super.getSupportParentActivityIntent();
        if (up != null && product != null) {
            up.putExtra(CategoriesActivity.EXTRA_TAB, product.category);
        }
        return up;
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (fromCategories) {
            // Nadrejeni zaslon je že v skladu aktivnosti -> vrnemo se nanj (onNewIntent, singleTop).
            return super.onSupportNavigateUp();
        }
        // Prišli smo z glavnega zaslona ali iz priljubljenih: sestavimo pravilen sklad
        // Glavni zaslon -> Kategorije (zavihek izdelka).
        Intent up = getSupportParentActivityIntent();
        if (up == null) return super.onSupportNavigateUp();
        TaskStackBuilder.create(this).addNextIntentWithParentStack(up).startActivities();
        finish();
        return true;
    }
}
