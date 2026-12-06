package com.example.usernavigationandworkingwithmenus.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.usernavigationandworkingwithmenus.DetailActivity;
import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.data.ProductRepository;
import com.example.usernavigationandworkingwithmenus.util.CatalogState;
import com.example.usernavigationandworkingwithmenus.util.ProductActions;

import java.util.List;

/**
 * Fragment s seznamom izdelkov (RecyclerView). Uporablja se za:
 * - posamezen zavihek kategorije (ViewPager2),
 * - seznam vseh izdelkov na glavnem zaslonu,
 * - seznam priljubljenih.
 */
public class ProductListFragment extends Fragment {

    public static final int MODE_ALL = 0;
    public static final int MODE_CATEGORY = 1;
    public static final int MODE_FAVORITES = 2;

    private static final String ARG_MODE = "mode";
    private static final String ARG_CATEGORY = "category";
    private static final String ARG_EMBEDDED = "embedded";

    private int mode;
    private int category;
    private boolean embedded;

    private ContextMenuRecyclerView recyclerView;
    private View emptyView;
    private TextView emptyText;
    private ProductAdapter adapter;
    private Boolean currentGrid;
    private final Runnable stateListener = this::reload;

    public static ProductListFragment newInstance(int mode, int category, boolean embedded) {
        ProductListFragment f = new ProductListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_MODE, mode);
        args.putInt(ARG_CATEGORY, category);
        args.putBoolean(ARG_EMBEDDED, embedded);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = requireArguments();
        mode = args.getInt(ARG_MODE, MODE_ALL);
        category = args.getInt(ARG_CATEGORY, -1);
        embedded = args.getBoolean(ARG_EMBEDDED, false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recycler);
        emptyView = view.findViewById(R.id.empty_view);
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new ProductAdapter(requireContext(), this::openProduct);
        recyclerView.setAdapter(adapter);

        if (embedded) {
            // Seznam je znotraj NestedScrollView na glavnem zaslonu.
            recyclerView.setNestedScrollingEnabled(false);
            recyclerView.setPadding(0, 0, 0, 0);
        }

        // Kontekstni meni ob dolgem dotiku na element seznama/mreže.
        registerForContextMenu(recyclerView);
        recyclerView.setLongClickable(false); // samo elementi, ne prazen prostor

        CatalogState.addListener(stateListener);
        reload();
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    @Override
    public void onDestroyView() {
        CatalogState.removeListener(stateListener);
        if (recyclerView != null) unregisterForContextMenu(recyclerView);
        recyclerView = null;
        super.onDestroyView();
    }

    private void applyLayoutManager() {
        boolean grid = CatalogState.isGridMode();
        if (currentGrid != null && currentGrid == grid && recyclerView.getLayoutManager() != null) return;
        currentGrid = grid;
        Context c = requireContext();
        int span = getResources().getInteger(R.integer.grid_span);
        recyclerView.setLayoutManager(grid ? new GridLayoutManager(c, span) : new LinearLayoutManager(c));
        adapter.setGrid(grid);
    }

    /** Ponovno naloži podatke iz podatkovne zbirke in osveži prikaz. */
    public void reload() {
        if (recyclerView == null || !isAdded()) return;
        applyLayoutManager();

        int cat;
        boolean favOnly;
        if (mode == MODE_CATEGORY) {
            cat = category;
            favOnly = CatalogState.isFavoritesOnly();
        } else if (mode == MODE_FAVORITES) {
            cat = -1;
            favOnly = true;
        } else {
            cat = CatalogState.getFilterCategory();
            favOnly = CatalogState.isFavoritesOnly();
        }
        ProductListHost host = listHost();
        String query = host != null ? host.getSearchQuery() : "";

        List<Product> list = ProductRepository.get(requireContext())
                .getProducts(cat, favOnly, query, CatalogState.getSortMode());
        adapter.submit(list);

        boolean empty = list.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            if (query != null && !query.isEmpty()) {
                emptyText.setText(R.string.empty_search);
            } else if (mode == MODE_FAVORITES) {
                emptyText.setText(R.string.empty_favorites);
            } else {
                emptyText.setText(R.string.empty_list);
            }
        }
        if (host != null) host.onListCountChanged(list.size());
    }

    @Nullable
    private ProductListHost listHost() {
        return (getActivity() instanceof ProductListHost) ? (ProductListHost) getActivity() : null;
    }

    private void openProduct(Product p) {
        ProductListHost host = listHost();
        if (host != null && host.onProductSelected(p.id)) return;
        // Descendant Navigation: seznam -> podrobnosti
        startActivity(DetailActivity.newIntent(requireContext(), p.id, mode == MODE_CATEGORY));
    }

    // ---------------- Kontekstni meni ----------------

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (!(menuInfo instanceof ContextMenuRecyclerView.RecyclerContextMenuInfo)) return;
        long id = ((ContextMenuRecyclerView.RecyclerContextMenuInfo) menuInfo).id;
        Product p = ProductRepository.get(requireContext()).getById(id);
        if (p != null) {
            ProductActions.inflateContextMenu(requireActivity(), menu, p);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Ker sistem pokliče metodo v vseh fragmentih, preverimo, ali je meni nastal v tem seznamu.
        if (item.getMenuInfo() instanceof ContextMenuRecyclerView.RecyclerContextMenuInfo) {
            ContextMenuRecyclerView.RecyclerContextMenuInfo info =
                    (ContextMenuRecyclerView.RecyclerContextMenuInfo) item.getMenuInfo();
            if (recyclerView != null && info.source == recyclerView) {
                return ProductActions.handleContextItem(requireActivity(), item.getItemId(), info.id, null);
            }
        }
        return super.onContextItemSelected(item);
    }
}
