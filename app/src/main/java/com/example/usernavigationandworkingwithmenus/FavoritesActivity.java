package com.example.usernavigationandworkingwithmenus;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.usernavigationandworkingwithmenus.ui.ProductListFragment;
import com.example.usernavigationandworkingwithmenus.ui.ProductListHost;
import com.example.usernavigationandworkingwithmenus.util.Formatters;
import com.example.usernavigationandworkingwithmenus.util.MenuHelper;
import com.example.usernavigationandworkingwithmenus.util.WindowInsetsHelper;

/**
 * Seznam vseh priljubljenih izdelkov (možnost Priljubljeno v navigacijskem predalu).
 */
public class FavoritesActivity extends BaseActivity implements ProductListHost {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, true);
        WindowInsetsHelper.apply(findViewById(R.id.coordinator), findViewById(R.id.app_bar));

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container,
                            ProductListFragment.newInstance(ProductListFragment.MODE_FAVORITES, -1, false))
                    .commit();
        }
    }

    @Override
    public void onListCountChanged(int count) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(Formatters.productCount(this, count));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_list, menu);
        menu.findItem(R.id.action_search).setVisible(false);
        menu.findItem(R.id.filter_favorites).setVisible(false);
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
}
